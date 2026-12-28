package jp.co.scft.shienbe.message.dto;

public class MessageDeleteResponse {
    private String deletedText;
    private Long messageId;
    private Long roomId;

    public MessageDeleteResponse() {
    }

    public MessageDeleteResponse(String deletedText, Long messageId, Long roomId) {
        this.deletedText = deletedText;
        this.messageId = messageId;
        this.roomId = roomId;
    }

    public String getDeletedText() {
        return deletedText;
    }

    public void setDeletedText(String deletedText) {
        this.deletedText = deletedText;
    }

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }
}

