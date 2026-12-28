package jp.co.scft.shienbe.canned.dto;

import jp.co.scft.shienbe.canned.model.MyTempCannedMessage;

public record CannedCreateRequest(
        String japaneseText,
        String nativeText
        
) {
    public MyTempCannedMessage toMyTempCannedMessageEntity() {
        MyTempCannedMessage message = new MyTempCannedMessage();
        message.setJapaneseText(japaneseText);
        message.setNativeText(nativeText);
        return message;
    }
}
