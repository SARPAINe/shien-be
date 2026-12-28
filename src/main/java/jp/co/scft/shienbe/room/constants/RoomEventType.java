package jp.co.scft.shienbe.room.constants;

import java.util.Map;

public enum RoomEventType {
    MEMBER_ADDED("{inviter} が {invitees} を招待しました"),
    MEMBER_LEFT("{user} が退室しました"),
    ROOM_NAME_UPDATED("{user} updated the room name to {newRoomName}");

    private final String messageTemplate;

    RoomEventType(String messageTemplate) {
        this.messageTemplate = messageTemplate;
    }

    public String getMessageTemplate() {
        return messageTemplate;
    }

    /**
     * Format the event message by replacing placeholders with actual values
     * @param params key-value pairs for placeholder replacement
     * @return formatted message
     */
    public String formatMessage(Map<String, String> params) {
        String message = messageTemplate;
        for (Map.Entry<String, String> entry : params.entrySet()) {
            message = message.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return message;
    }
}
