package jp.co.scft.shienbe.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.websockets.next.OnClose;
import io.quarkus.websockets.next.OnOpen;
import io.quarkus.websockets.next.OnTextMessage;
import io.quarkus.websockets.next.WebSocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.message.dto.MessageTranslationRequest;
import jp.co.scft.shienbe.room.dto.RoomDto;
import jp.co.scft.shienbe.room.service.RoomServiceInterface;
import jp.co.scft.shienbe.websocket.dto.MessageSeenEvent;
import jp.co.scft.shienbe.websocket.dto.WebSocketMessagePayload;
import org.jboss.logging.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * WebSocket endpoint for multi-room chat
 * Single global connection per user that can join/leave multiple rooms
 *
 * WebSocket URL: ws://localhost:8080/api/v1/chat?token=jwt_token
 * Requires JWT token authentication
 * UserId is extracted from the JWT token
 */
@WebSocket(path = "/api/v1/chat/ws")
public class ChatWebSocket {

    @Inject
    Logger logger;

    @Inject
    ChatRoomSessionManager sessionManager;

    @Inject
    ChatEventHandler eventHandler;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    WebSocketJwtValidator jwtValidator;

    @Inject
    RoomServiceInterface roomService;

    // Map to store userId by connection ID for efficient O(1) lookup
    private final ConcurrentHashMap<String, String> connectionUserMap = new ConcurrentHashMap<>();

    /**
     * Called when a WebSocket connection is opened
     * Requires JWT token as query parameter: ws://localhost:8080/api/v1/chat?token=jwt_token
     * UserId is extracted from the JWT token
     */
    @OnOpen
    public void onOpen(WebSocketConnection connection) {
        // Log detailed connection information
        logger.infof("=== New WebSocket Connection Attempt ===");
        logger.infof("Connection ID: %s", connection.id());
        logger.infof("Remote Address: %s", connection.handshakeRequest().header("X-Forwarded-For"));
        logger.infof("User-Agent: %s", connection.handshakeRequest().header("User-Agent"));
        logger.infof("Origin: %s", connection.handshakeRequest().header("Origin"));
        logger.infof("Referer: %s", connection.handshakeRequest().header("Referer"));
        logger.infof("Query String: %s", connection.handshakeRequest().query());
        logger.infof("Path: %s", connection.handshakeRequest().path());

        // Extract JWT token from query parameter
        String queryString = connection.handshakeRequest().query();
        System.out.println("Query String: " + queryString);
        String token = extractTokenFromQuery(queryString);

        if (token == null || token.trim().isEmpty()) {
            logger.error("Connection rejected: JWT token is required");
            sendErrorAndClose(connection, "Authentication required: Missing JWT token");
            return;
        }

        // Validate JWT token and extract userId and sessionId
        var authInfoOptional = jwtValidator.validateAndExtractAuthInfo(token);
        System.out.println("Auth info: " + authInfoOptional);
        if (authInfoOptional.isEmpty()) {
            logger.error("Connection rejected: Invalid or expired JWT token, or session mismatch");
            sendErrorAndClose(connection, "Authentication failed: Invalid token or session expired");
            return;
        }

        var authInfo = authInfoOptional.get();
        String userId = String.valueOf(authInfo.userId());
        String sessionId = authInfo.sessionId();

        // Close any existing connection for this user with different session ID
        Optional<WebSocketConnection> existingConnection = sessionManager.getConnection(userId);
        System.out.println("Existing Connection: " + existingConnection);
        if (existingConnection.isPresent() && !existingConnection.get().id().equals(connection.id())) {
            logger.infof("Closing existing connection for user: %s (different session or same session reconnect)", userId);
            sendErrorAndClose(existingConnection.get(), "Another device has connected with your account");
            try {
                onClose(existingConnection.get());
            } catch (Exception e) {
                logger.errorf(e, "Failed to close existing connection for user: %s", userId);
            }
        }

        // Store userId in map for efficient O(1) retrieval using connection ID
        connectionUserMap.put(connection.id(), userId);

        // Register the user's connection with session ID
        sessionManager.registerConnection(userId, sessionId, connection);

        logger.infof("WebSocket connection opened for user: %s with session: %s", userId, sessionId);

        // Fetch all rooms the user is a member of and auto-join them
        try {
            List<RoomDto> userRooms = roomService.getAllRoomsByUserId(100, 0, Long.parseLong(userId));

            if (!userRooms.isEmpty()) {
                // Auto-join all rooms
                eventHandler.handleJoinRooms(userId, userRooms);
                logger.infof("User %s auto-joined %d rooms", userId, userRooms.size());
            } else {
                // Send welcome message when no rooms
                WebSocketMessagePayload welcome = new WebSocketMessagePayload(
                    WebSocketMessagePayload.MessageType.ROOM_INFO,
                    null,
                    null,
                    null,
                    "Connected to chat server. You are not a member of any rooms yet.",
                    System.currentTimeMillis(),
                    null,
                    null,
                    null,
                    null,
                    null
                );
                connection.sendTextAndAwait(objectMapper.writeValueAsString(welcome));
            }
        } catch (Exception e) {
            logger.error("Failed to auto-join rooms or send welcome message", e);
            // Still allow connection even if auto-join fails
            try {
                WebSocketMessagePayload errorMsg = new WebSocketMessagePayload(
                    WebSocketMessagePayload.MessageType.ROOM_INFO,
                    null,
                    null,
                    null,
                    "Connected to chat server. Failed to auto-join rooms.",
                    System.currentTimeMillis(),
                    null,
                    null,
                    null,
                    null,
                    null
                );
                connection.sendTextAndAwait(objectMapper.writeValueAsString(errorMsg));
            } catch (Exception ex) {
                logger.error("Failed to send error message", ex);
            }
        }
    }

    /**
     * Called when a WebSocket connection is closed
     */
    @OnClose
    public void onClose(WebSocketConnection connection) {
        // Get userId from map using connection ID (O(1) operation)
        String userId = connectionUserMap.remove(connection.id());

        if (userId != null) {
            // Get all rooms user was in
            var rooms = sessionManager.getUserRooms(userId);

            eventHandler.handleLeaveRooms(userId, rooms);

            // Remove the connection
            sessionManager.removeConnection(userId);

            logger.infof("WebSocket connection closed for user: %s", userId);
        }
    }

    /**
     * Called when a text message is received
     * Expected message format:
     * {
     *   "type": "JOIN_ROOM|LEAVE_ROOM|CHAT_MESSAGE",
     *   "roomId": "room123",
     *   "username": "John Doe",
     *   "message": "Hello world"
     * }
     */
    @OnTextMessage
    public void onMessage(String message, WebSocketConnection connection) {
        // Get userId from map using connection ID (O(1) operation)
        String userId = connectionUserMap.get(connection.id());

        if (userId == null) {
            logger.error("Message rejected: Connection not registered");
            sendErrorAndClose(connection, "Connection not authenticated");
            return;
        }

        try {
            // Parse incoming message
            WebSocketMessagePayload payload = objectMapper.readValue(message, WebSocketMessagePayload.class);

            if (payload.type() == null) {
                sendError(connection, null, "Message type is required");
                return;
            }

            // Handle different message types
            switch (payload.type()) {
                case CREATE_ROOM:
                    // CREATE_ROOM doesn't require roomId validation since it's being created
                    if (payload.data() == null) {
                        sendError(connection, null, "Member IDs are required for room creation");
                        return;
                    }

                    String newRoomId = payload.roomId();
                    if (newRoomId == null || newRoomId.trim().isEmpty()) {
                        sendError(connection, null, "Room ID is required for room creation");
                        return;
                    }

                    // Extract member IDs from data field (expecting a List of String)
                    try {
                        @SuppressWarnings("unchecked")
                        List<String> memberIds = new ArrayList<>((List<String>) payload.data());

                        // Automatically add creator to the member list if not already present
                        if (!memberIds.contains(userId)) {
                            memberIds.add(userId);
                            logger.debugf("Added creator userId %s to member list", userId);
                        }

                        logger.infof("Creating room %s with %d members by user %s", newRoomId, memberIds.size(), userId);
                        eventHandler.handleCreateRoom(userId, newRoomId, memberIds);
                    } catch (ClassCastException e) {
                        sendError(connection, null, "Invalid member IDs format. Expected array of user IDs.");
                        logger.error("Invalid member IDs format for room creation", e);
                    }
                    break;

                case CHAT_MESSAGE:
                    if (payload.roomId() == null || payload.roomId().trim().isEmpty()) {
                        sendError(connection, null, "Room ID is required");
                        return;
                    }
                    String roomId = payload.roomId();
                    String username = payload.username() != null ? payload.username() : userId;

                    // Extract imageKeys from data field if present
                    List<String> imageKeys = new ArrayList<>();
                    if (payload.data() != null) {
                        try {
                            @SuppressWarnings("unchecked")
                            Map<String, Object> data = (Map<String, Object>) payload.data();
                            if (data.containsKey("imageKeys")) {
                                @SuppressWarnings("unchecked")
                                List<String> keys = (List<String>) data.get("imageKeys");
                                if (keys != null) {
                                    imageKeys.addAll(keys);
                                }
                            }
                        } catch (ClassCastException e) {
                            logger.warn("Invalid imageKeys format in message data", e);
                        }
                    }

                    // Message body or images must be present (at least one)
                    if ((payload.message() == null || payload.message().trim().isEmpty()) && imageKeys.isEmpty()) {
                        sendError(connection, roomId, "Message content or images are required");
                        return;
                    }

                    logger.infof("Chat message received from user %s: %d images", userId, imageKeys.size());
                    eventHandler.handleChatMessage(userId, username, roomId, payload.message(), imageKeys);
                    break;

                case TTT_MESSAGE:
                    if (payload.roomId() == null || payload.roomId().trim().isEmpty()) {
                        sendError(connection, null, "Room ID is required");
                        return;
                    }
                    if (payload.messageId() == null) {
                        sendError(connection, payload.roomId(), "Message ID is required");
                        return;
                    }
                    if (payload.data() == null) {
                        sendError(connection, payload.roomId(), "Translation data is required");
                        return;
                    }

                    try {
                        // Extract translation data from payload
                        @SuppressWarnings("unchecked")
                        Map<String, Object> translationData = (Map<String, Object>) payload.data();

                        // messageId is now at the root level of payload
                        Long messageId = payload.messageId();

                        // Build translation request with only provided translations
                        MessageTranslationRequest translationRequest =
                            new MessageTranslationRequest(
                                (String) translationData.get("japaneseText"),
                                (String) translationData.get("vietnameseText"),
                                (String) translationData.get("indonesianText"),
                                (String) translationData.get("tagalogText")
                            );

                        logger.infof("Translation update received for message %d from user %s", messageId, userId);
                        eventHandler.handleTranslationMessage(userId, payload.roomId(), messageId, translationRequest);
                    } catch (ClassCastException | NumberFormatException e) {
                        sendError(connection, payload.roomId(), "Invalid translation data format");
                        logger.error("Invalid translation data format", e);
                    }
                    break;

                case MESSAGE_SEEN:
                    logger.infof("Message seen payload: ", payload);
                    if (payload.roomId() == null || payload.roomId().trim().isEmpty()) {
                        sendError(connection, null, "Room ID is required");
                        return;
                    }
                    if (payload.data() == null) {
                        sendError(connection, payload.roomId(), "Message ID and Room sequence is required");
                        return;
                    }

                    try {
                        // Extract roomSeq from data field
                        @SuppressWarnings("unchecked")
                        Map<String, Object> seenData = (Map<String, Object>) payload.data();

                        if (!seenData.containsKey("roomSeq")) {
                            sendError(connection, payload.roomId(), "roomSeq is required in data");
                            return;
                        }

                        Long roomSeq = null;
                        Object roomSeqObj = seenData.get("roomSeq");
                        if (roomSeqObj instanceof Number) {
                            roomSeq = ((Number) roomSeqObj).longValue();
                        } else if (roomSeqObj instanceof String) {
                            roomSeq = Long.parseLong((String) roomSeqObj);
                        }

                        if (roomSeq == null) {
                            sendError(connection, payload.roomId(), "Invalid roomSeq format");
                            return;
                        }

                        // Create MessageSeenEvent
                        Long roomIdLong = Long.parseLong(payload.roomId());
                        MessageSeenEvent messageSeenEvent =
                            new MessageSeenEvent(
                                roomIdLong,
                                payload.messageId(),
                                roomSeq
                            );

                        logger.infof("Message seen received for message %d (roomSeq=%d) from user %s in room %s",
                            payload.messageId(), roomSeq, userId, payload.roomId());
                        eventHandler.handleMessageSeen(userId, messageSeenEvent);
                    } catch (ClassCastException | NumberFormatException e) {
                        sendError(connection, payload.roomId(), "Invalid message seen data format");
                        logger.error("Invalid message seen data format", e);
                    }
                    break;

                default:
                    sendError(connection, payload.roomId(), "Unknown message type: " + payload.type());
                    logger.warnf("Unknown message type: %s", payload.type());
            }

        } catch (Exception e) {
            logger.error("Error processing message", e);
            sendError(connection, null, "Failed to process message: " + e.getMessage());
        }
    }

    /**
     * Send an error message back to the client
     */
    private void sendError(WebSocketConnection connection, String roomId, String errorMessage) {
        try {
            WebSocketMessagePayload error = WebSocketMessagePayload.error(roomId, errorMessage);
            connection.sendTextAndAwait(objectMapper.writeValueAsString(error));
        } catch (Exception e) {
            logger.error("Failed to send error message", e);
        }
    }

    /**
     * Send an error message and close the connection
     */
    private void sendErrorAndClose(WebSocketConnection connection, String errorMessage) {
        try {
            WebSocketMessagePayload error = WebSocketMessagePayload.error(null, errorMessage);
            connection.sendTextAndAwait(objectMapper.writeValueAsString(error));
        } catch (Exception e) {
            logger.error("Failed to send error message", e);
        } finally {
            connection.closeAndAwait();
        }
    }

    /**
     * Extract token parameter from query string
     * @param queryString Query string in format "token=value"
     * @return token value or null if not found
     */
    private String extractTokenFromQuery(String queryString) {
        if (queryString == null || queryString.isEmpty()) {
            return null;
        }

        // Parse query string: token=value or param1=value1&token=value2
        String[] params = queryString.split("&");
        for (String param : params) {
            String[] keyValue = param.split("=", 2);
            if (keyValue.length == 2 && "token".equals(keyValue[0])) {
                return keyValue[1];
            }
        }

        return null;
    }
}

