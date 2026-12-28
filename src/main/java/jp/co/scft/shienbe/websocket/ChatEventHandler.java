package jp.co.scft.shienbe.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.message.dto.MessageCreateRequest;
import jp.co.scft.shienbe.message.dto.MessageDto;
import jp.co.scft.shienbe.message.dto.MessageImageDto;
import jp.co.scft.shienbe.message.dto.MessageTranslationDto;
import jp.co.scft.shienbe.message.dto.MessageTranslationRequest;
import jp.co.scft.shienbe.message.service.MessageImageService;
import jp.co.scft.shienbe.message.service.MessageServiceInterface;
import jp.co.scft.shienbe.room.dto.RoomDto;
import jp.co.scft.shienbe.room.dto.RoomEventDto;
import jp.co.scft.shienbe.user.User;
import jp.co.scft.shienbe.user.repository.UserRepositoryInterface;
import jp.co.scft.shienbe.websocket.dto.MessageSeenEvent;
import jp.co.scft.shienbe.websocket.dto.WebSocketMessagePayload;
import jp.co.scft.shienbe.websocket.service.ReadReceiptService;
import jp.co.scft.shienbe.websocket.dto.ReadReceiptUpdateResult;
import org.jboss.logging.Logger;

import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Service for handling chat events and broadcasting messages
 */
@ApplicationScoped
public class ChatEventHandler {

    @Inject
    Logger logger;

    @Inject
    ChatRoomSessionManager sessionManager;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    UserRepositoryInterface userRepository;

    @Inject
    MessageServiceInterface messageService;

    @Inject
    MessageImageService messageImageService;

    @Inject
    ReadReceiptService readReceiptService;

    /**
     * Handle user joining multiple rooms
     */
    public void handleJoinRooms(String userId, List<RoomDto> rooms) {
        for (RoomDto room : rooms) {
            sessionManager.joinRoom(userId, String.valueOf(room.roomId()));
        }

        // Send one combined ROOM_INFO payload
        WebSocketMessagePayload roomInfo = new WebSocketMessagePayload(
            WebSocketMessagePayload.MessageType.ROOM_INFO,
            null,
            null,
            null,
            "Auto-joined " + rooms.size() + " rooms.",
            System.currentTimeMillis(),
            null,
            null,
            null,
            null,
            rooms
        );

        sendToUser(userId, roomInfo);
    }

    /**
     * Handle user leaving multiple rooms (or single room)
     */
    public void handleLeaveRooms(String userId, Set<String> roomIds) {
        if (roomIds == null || roomIds.isEmpty()) {
            return;
        }
        var roomCount = roomIds.size();

        for (String roomId : roomIds) {
            sessionManager.leaveRoom(userId, roomId);
        }

        // Don't send notification to user during disconnect - connection is already closed
        // Just log the action
        logger.infof("User %s left %d room(s): %s", userId, roomCount, String.join(", ", roomIds));
    }

    /**
     * Handle adding users to a WebSocket room when they are added via API
     * Only joins users who have an active WebSocket connection
     */
    public void handleAddUsersToRoom(String roomId, List<String> userIds) {
        if (roomId == null || roomId.trim().isEmpty() || userIds == null || userIds.isEmpty()) {
            return;
        }

        int joinedCount = 0;
        int offlineCount = 0;

        for (String userId : userIds) {
            // Check if user has an active WebSocket connection
            if (sessionManager.getConnection(userId).isPresent()) {
                boolean joined = sessionManager.joinRoom(userId, roomId);
                if (joined) {
                    joinedCount++;
                    logger.infof("User %s added to WebSocket room %s (online)", userId, roomId);
                }
            } else {
                offlineCount++;
                logger.debugf("User %s is offline - will auto-join room %s on next connection", userId, roomId);
            }
        }

        logger.infof("Added users to WebSocket room %s: %d online, %d offline", roomId, joinedCount, offlineCount);
    }

    /**
     * Handle creating a room and auto-joining members who have active WebSocket connections
     *
     * @param creatorUserId The user who created the room
     * @param roomId The ID of the room to create
     * @param memberIds List of user IDs to add to the room
     */
    public void handleCreateRoom(String creatorUserId, String roomId, List<String> memberIds) {
        if (roomId == null || roomId.trim().isEmpty()) {
            logger.warn("Room ID is required for room creation");
            sendError(creatorUserId, null, "Room ID is required");
            return;
        }

        if (memberIds == null || memberIds.isEmpty()) {
            logger.warn("At least one member is required for room creation");
            sendError(creatorUserId, roomId, "At least one member is required");
            return;
        }

        // Track successfully joined members
        int joinedCount = 0;
        int offlineCount = 0;

        // Add each member who has an active connection
        for (String memberId : memberIds) {
            if (sessionManager.getConnection(memberId).isPresent()) {
                // User is online - join them to the room
                boolean joined = sessionManager.joinRoom(memberId, roomId);
                if (joined) {
                    joinedCount++;

                    // Notify the member they've been added to a new room
                    WebSocketMessagePayload notification = new WebSocketMessagePayload(
                        WebSocketMessagePayload.MessageType.CREATE_ROOM,
                        roomId,
                        null,
                        null,
                        String.format("You have been added to room %s", roomId),
                        System.currentTimeMillis(),
                        null,
                        null,
                        null,
                        null,
                        Map.of(
                            "action", "ROOM_CREATED",
                            "roomId", roomId,
                            "addedBy", creatorUserId
                        )
                    );
                    sendToUser(memberId, notification);

                    logger.infof("User %s joined room %s (online)", memberId, roomId);
                }
            } else {
                // User is offline
                offlineCount++;
                logger.debugf("User %s is offline - skipping auto-join for room %s", memberId, roomId);
            }
        }

        // Send confirmation to the creator
        WebSocketMessagePayload confirmation = new WebSocketMessagePayload(
            WebSocketMessagePayload.MessageType.ROOM_INFO,
            roomId,
            null,
            null,
            String.format("Room created successfully. %d member(s) joined, %d offline",
                joinedCount, offlineCount),
            System.currentTimeMillis(),
            null,
            null,
            null,
            null,
            Map.of(
                "action", "ROOM_CREATED",
                "roomId", roomId,
                "joinedCount", joinedCount,
                "offlineCount", offlineCount,
                "totalMembers", memberIds.size()
            )
        );
        sendToUser(creatorUserId, confirmation);

        logger.infof("Room %s created by user %s with %d online members (out of %d total)",
            roomId, creatorUserId, joinedCount, memberIds.size());
    }

    /**
     * Handle chat message from a user with optional images
     */
    public void handleChatMessage(String userId, String username, String roomId, String message, List<String> imageKeys) {
        // Verify user is in the room
        if (!sessionManager.isUserInRoom(userId, roomId)) {
            logger.warnf("User %s is not in room %s", userId, roomId);
            sendError(userId, roomId, "You are not in this room");
            return;
        }

        try {
            // Get sender's native language from user repository
            String senderLanguage = null;
            Optional<User> userOptional = userRepository.findById(Long.parseLong(userId));
            if (userOptional.isPresent()) {
                senderLanguage = userOptional.get().getNativeLanguage();
                logger.debugf("User %s native language: %s", userId, senderLanguage);
            } else {
                logger.warnf("User %s not found, translation will not be saved", userId);
            }

            // Persist message to database and update room statistics in a single transaction
            MessageCreateRequest request = new MessageCreateRequest(Long.parseLong(roomId), message, null, senderLanguage, imageKeys);
            MessageDto savedMessage = messageService.createMessage(request, Long.parseLong(userId));

            System.out.println("Created at: " + savedMessage.createdAt());

            logger.infof("Message persisted: ID=%d, roomSeq=%d, room=%s, user=%s, imageCount=%d",
                savedMessage.messageId(), savedMessage.roomSeq(), roomId, userId,
                imageKeys != null ? imageKeys.size() : 0);

            // Create message images with presigned URLs if image keys provided
            List<MessageImageDto> messageImages = List.of();
            if (imageKeys != null && !imageKeys.isEmpty()) {
                messageImages = messageImageService.createMessageImages(savedMessage.messageId(), imageKeys);
                logger.infof("Created %d message images with presigned URLs for message %d",
                    messageImages.size(), savedMessage.messageId());
            }

            // Build data map with all message information
            Map<String, Object> messageData = new HashMap<>();
            messageData.put("messageId", savedMessage.messageId());
            messageData.put("roomSeq", savedMessage.roomSeq());
            messageData.put("senderUserId", savedMessage.senderUserId());
            messageData.put("firstName", savedMessage.firstName() != null ? savedMessage.firstName() : "");
            messageData.put("lastName", savedMessage.lastName() != null ? savedMessage.lastName() : "");
            messageData.put("avatarUrl", savedMessage.avatarUrl() != null ? savedMessage.avatarUrl() : "");
            messageData.put("messageSeen", savedMessage.messageSeen());
            messageData.put("senderLanguage", savedMessage.senderLanguage());
            messageData.put("body", savedMessage.body()); // MessageBodyDto will be serialized as JSON object
            messageData.put("metadata", savedMessage.metadata() != null ? savedMessage.metadata() : "");
            messageData.put("isDeleted", savedMessage.isDeleted());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");
            messageData.put("createdAt", formatter.format(savedMessage.createdAt()));
            messageData.put("images", messageImages); // Include message images with presigned URLs

            // Create payload with all message data
            WebSocketMessagePayload payload = new WebSocketMessagePayload(
                WebSocketMessagePayload.MessageType.CHAT_MESSAGE,
                roomId,
                userId,
                username,
                message,
                System.currentTimeMillis(),
                null,
                null,
                null,
                null,
                messageData
            );

            // Broadcast message to all users in the room
            broadcastToRoom(roomId, payload);

            logger.debugf("Message from %s in room %s broadcasted: %s (with %d images)",
                username, roomId, message, messageImages.size());

        } catch (Exception e) {
            logger.errorf(e, "Failed to save message from user %s in room %s", userId, roomId);
            sendError(userId, roomId, "Failed to send message: " + e.getMessage());
        }
    }

    /**
     * Handle translation message update
     * Updates the translation table and broadcasts the translated message to all room members
     */
    public void handleTranslationMessage(String userId, String roomId, Long messageId, MessageTranslationRequest translationRequest) {
        // Verify user is in the room
        if (!sessionManager.isUserInRoom(userId, roomId)) {
            logger.warnf("User %s is not in room %s", userId, roomId);
            sendError(userId, roomId, "You are not in this room");
            return;
        }

        try {
            String senderLanguage = null;
            Optional<User> senderOptional = userRepository.findById(Long.parseLong(userId));
            if (senderOptional.isPresent()) {
                senderLanguage = senderOptional.get().getNativeLanguage();
                logger.debugf("Message %d sender's native language: %s", messageId, senderLanguage);
            }
            // Update translation in database
            MessageTranslationDto translation = messageService.createOrUpdateTranslation(messageId, translationRequest);

            logger.infof("Translation updated for message ID=%d by user %s", messageId, userId);

            // Broadcast translation update to all users in the room
            // Build translation data with only text fields
            Map<String, Object> translationData = new HashMap<>();

            // Add available translations
            if (translation.japaneseText() != null) {
                translationData.put("japaneseText", translation.japaneseText());
            }
            if (translation.vietnameseText() != null) {
                translationData.put("vietnameseText", translation.vietnameseText());
            }
            if (translation.indonesianText() != null) {
                translationData.put("indonesianText", translation.indonesianText());
            }
            if (translation.tagalogText() != null) {
                translationData.put("tagalogText", translation.tagalogText());
            }

            WebSocketMessagePayload payload = new WebSocketMessagePayload(
                WebSocketMessagePayload.MessageType.TTT_MESSAGE,
                roomId,
                userId,
                null,
                null,
                System.currentTimeMillis(),
                translation.messageId(),
                translation.translationId(),
                senderLanguage,
                null,
                translationData
            );

            // Broadcast to all users in the room
            broadcastToRoom(roomId, payload);

            logger.debugf("Translation for message %d broadcasted to room %s with senderLanguage=%s", messageId, roomId, senderLanguage);

        } catch (Exception e) {
            logger.errorf(e, "Failed to update translation for message %d by user %s", messageId, userId);
            sendError(userId, roomId, "Failed to update translation: " + e.getMessage());
        }
    }

    /**
     * Handle message seen event from a user
     * Updates read receipt and broadcasts to all room members
     *
     * @param userId The user who saw the message
     * @param event The message seen event containing roomId, messageId, and roomSeq
     */
    public void handleMessageSeen(String userId, MessageSeenEvent event) {
        String roomId = String.valueOf(event.roomId());

        // Verify user is in the room
        if (!sessionManager.isUserInRoom(userId, roomId)) {
            logger.warnf("User %s is not in room %s", userId, roomId);
            sendError(userId, roomId, "You are not in this room");
            return;
        }

        try {
            // Update read receipt in database
            ReadReceiptUpdateResult result = readReceiptService.updateLastReadSeq(
                Long.parseLong(userId),
                event.roomId(),
                event.roomSeq()
            );

            // If update was successful (returned non-null result)
            if (result != null) {
                // Build WebSocket payload for broadcasting
                Map<String, Object> eventData = new HashMap<>();
                eventData.put("roomId", event.roomId());
                eventData.put("userId", Long.parseLong(userId));
                eventData.put("oldLastReadSeq", result.oldLastReadSeq());
                eventData.put("newLastReadSeq", result.newLastReadSeq());

                // Create WebSocketMessagePayload for broadcast
                WebSocketMessagePayload payload = new WebSocketMessagePayload(
                    WebSocketMessagePayload.MessageType.READ_RECEIPT_UPDATED,
                    roomId,
                    userId,
                    null,
                    null,
                    System.currentTimeMillis(),
                    null,
                    null,
                    null,
                    null,
                    eventData
                );

                // Broadcast to all users in the room using existing broadcastToRoom method
                broadcastToRoom(roomId, payload);

                logger.infof("Read receipt updated for user %s in room %s: %d -> %d",
                    userId, roomId, result.oldLastReadSeq(), result.newLastReadSeq());
            } else {
                logger.debugf("Read receipt not updated for user %s in room %s (seq not advanced)", userId, roomId);
            }

        } catch (Exception e) {
            logger.errorf(e, "Failed to handle message seen for user %s in room %s", userId, roomId);
            sendError(userId, roomId, "Failed to update read receipt: " + e.getMessage());
        }
    }

    /**
     * Broadcast a message to all users in a specific room
     * Only sends to connections with valid session IDs
     */
    public void broadcastToRoom(String roomId, WebSocketMessagePayload payload) {
        Set<String> members = sessionManager.getRoomMembers(roomId);

        for (String memberId : members) {
            // Get client connection with session ID
            var clientConnectionOpt = sessionManager.getClientConnection(memberId);
            if (clientConnectionOpt.isEmpty()) {
                logger.debugf("No active connection for user %s", memberId);
                continue;
            }

            var clientConnection = clientConnectionOpt.get();

            // Validate session ID against database
            try {
                String storedSessionId = userRepository.getSessionId(Long.parseLong(memberId));
                if (storedSessionId == null || !storedSessionId.equals(clientConnection.sessionId())) {
                    logger.debugf("Session ID mismatch for user %s - not sending event. Connection: %s, DB: %s",
                        memberId, clientConnection.sessionId(), storedSessionId);
                    continue;
                }

                // Check if connection is still open before sending
                if (!clientConnection.socket().isClosed()) {
                    clientConnection.socket().sendTextAndAwait(toJson(payload));
                } else {
                    logger.debugf("Skipping broadcast to user %s - connection is closed", memberId);
                }
            } catch (NumberFormatException e) {
                logger.errorf("Invalid userId format: %s", memberId);
            } catch (Exception e) {
                logger.debugf("Failed to broadcast to user %s (connection may be closed): %s", memberId, e.getMessage());
            }
        }
    }

    /**
     * Send a message to a specific user
     * Only sends if the connection has a valid session ID
     */
    public void sendToUser(String userId, WebSocketMessagePayload payload) {
        // Get client connection with session ID
        var clientConnectionOpt = sessionManager.getClientConnection(userId);
        if (clientConnectionOpt.isEmpty()) {
            logger.debugf("No active connection for user %s", userId);
            return;
        }

        var clientConnection = clientConnectionOpt.get();

        // Validate session ID against database
        try {
            String storedSessionId = userRepository.getSessionId(Long.parseLong(userId));
            if (storedSessionId == null || !storedSessionId.equals(clientConnection.sessionId())) {
                logger.debugf("Session ID mismatch for user %s - not sending event. Connection: %s, DB: %s",
                    userId, clientConnection.sessionId(), storedSessionId);
                return;
            }

            // Check if connection is still open before sending
            if (!clientConnection.socket().isClosed()) {
                clientConnection.socket().sendTextAndAwait(toJson(payload));
            } else {
                logger.debugf("Skipping message to user %s - connection is closed", userId);
            }
        } catch (NumberFormatException e) {
            logger.errorf("Invalid userId format: %s", userId);
        } catch (Exception e) {
            logger.debugf("Failed to send message to user %s (connection may be closed): %s", userId, e.getMessage());
        }
    }

    /**
     * Send room information to a user
     */
    private void sendRoomInfo(String userId, String roomId) {
        Set<String> members = sessionManager.getRoomMembers(roomId);

        WebSocketMessagePayload roomInfo = new WebSocketMessagePayload(
            WebSocketMessagePayload.MessageType.ROOM_INFO,
            roomId,
            null,
            null,
            "Room has " + members.size() + " members",
            System.currentTimeMillis(),
            null,
            null,
            null,
            null,
            members
        );

        sendToUser(userId, roomInfo);
    }

    /**
     * Broadcast a room event to all users in a room
     * Room events include: user added, user left, room updated
     */
    public void broadcastRoomEvent(Long roomId, RoomEventDto roomEvent, Integer memberCount) {
        broadcastRoomEvent(roomId, roomEvent, memberCount, null);
    }

    /**
     * Broadcast a room event to all users in a room with optional room name
     * Room events include: user added, user left, room updated
     */
    public void broadcastRoomEvent(Long roomId, RoomEventDto roomEvent, Integer memberCount, String roomName) {
        // Build event data with all room event details
        Map<String, Object> eventData = new HashMap<>();
        eventData.put("eventId", roomEvent.eventId());
        eventData.put("roomId", roomEvent.roomId());
        eventData.put("afterMessageId", roomEvent.afterMessageId());
        eventData.put("eventText", roomEvent.eventText());
        eventData.put("createdAt", roomEvent.createdAt() != null ? roomEvent.createdAt().toString() : null);

        // Add room name if provided (for room update events)
        if (roomName != null) {
            eventData.put("roomName", roomName);
        }

        WebSocketMessagePayload payload = new WebSocketMessagePayload(
            WebSocketMessagePayload.MessageType.ROOM_EVENT,
            String.valueOf(roomId),
            null,
            null,
            null,
            System.currentTimeMillis(),
            null,
            null,
            null,
            memberCount,
            eventData
        );

        // Broadcast to all users in the room
        broadcastToRoom(String.valueOf(roomId), payload);

        logger.infof("Room event broadcasted to room %d: %s", roomId, roomEvent.eventText());
    }

    /**
     * Broadcast message deletion event to all users in a room
     * @param roomId The room ID where the message was deleted
     * @param deletedText The deletion text (e.g., "User がメッセージを削除しました")
     * @param messageId The ID of the deleted message
     */
    public void broadcastMessageDelete(Long roomId, String deletedText, Long messageId) {
        // Build delete data matching the API response format
        Map<String, Object> deleteData = new java.util.HashMap<>();
        deleteData.put("deletedText", deletedText);
        deleteData.put("messageId", messageId);

        WebSocketMessagePayload payload = new WebSocketMessagePayload(
            WebSocketMessagePayload.MessageType.MESSAGE_DELETE,
            String.valueOf(roomId),
            null,
            null,
            null,
            System.currentTimeMillis(),
            null,
            null,
            null,
            null,
            deleteData
        );

        // Broadcast to all users in the room
        broadcastToRoom(String.valueOf(roomId), payload);

        logger.infof("Message delete event broadcasted to room %d: messageId=%d", roomId, messageId);
    }

    /**
     * Send error message to a user
     */
    private void sendError(String userId, String roomId, String errorMessage) {
        WebSocketMessagePayload error = WebSocketMessagePayload.error(roomId, errorMessage);
        sendToUser(userId, error);
    }

    /**
     * Convert payload to JSON string using Jackson ObjectMapper
     */
    private String toJson(WebSocketMessagePayload payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            logger.error("Failed to convert payload to JSON", e);
            return "{}";
        }
    }
}

