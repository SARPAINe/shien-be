package jp.co.scft.shienbe.message.dto;

public class MessageDeleteRequest {
    private Long messageId;

    public MessageDeleteRequest() {
    }

    public MessageDeleteRequest(Long messageId) {
        this.messageId = messageId;
    }

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }
}

