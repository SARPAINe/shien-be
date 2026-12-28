package jp.co.scft.shienbe.websocket.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * DTO for WebSocket message payload
 * Supports different message types for multi-room chat
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record WebSocketMessagePayload(
    MessageType type,
    String roomId,
    String userId,
    String username,
    String message,
    Long timestamp,
    Long messageId,
    Long translationId,
    String senderLanguage,
    Integer memberCount,
    Object data
) {

    public enum MessageType {
        JOIN_ROOM,              // User joins a room
        LEAVE_ROOM,             // User leaves a room
        CHAT_MESSAGE,           // Regular chat message
        CREATE_ROOM,            // Create a room and add members
        USER_JOINED,            // Notification that user joined
        USER_LEFT,              // Notification that user left
        ROOM_INFO,              // Room information
        ERROR,                  // Error message
        TTT_MESSAGE,            // Translation Text Message - update translations
        ROOM_EVENT,             // Room system event (user added/left)
        MESSAGE_DELETE,         // Message deleted by sender
        MESSAGE_SEEN,           // User has seen a message (incoming from client)
        READ_RECEIPT_UPDATED    // Read receipt updated (outgoing to clients)
    }

    // Compact constructor for default timestamp
    public WebSocketMessagePayload {
        if (timestamp == null) {
            timestamp = System.currentTimeMillis();
        }
    }

    // Convenience constructor for common use case
    public WebSocketMessagePayload(MessageType type, String roomId, String userId, String message) {
        this(type, roomId, userId, null, message, System.currentTimeMillis(), null, null, null, null, null);
    }

    // Static factory method for error messages
    public static WebSocketMessagePayload error(String roomId, String message) {
        return new WebSocketMessagePayload(
            MessageType.ERROR,
            roomId,
            null,
            null,
            message,
            System.currentTimeMillis(),
            null,
            null,
            null,
            null,
            null
        );
    }
}

