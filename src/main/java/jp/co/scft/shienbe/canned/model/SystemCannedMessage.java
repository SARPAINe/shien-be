package jp.co.scft.shienbe.canned.model;

public class SystemCannedMessage {
    private Long cannedId;
    private String japaneseText;
    private String vietnameseText;
    private String indonesianText;
    private String tagalogText;
    private String groupType; // ENUM('あいさつ', '報告', '生活')

    public SystemCannedMessage() {}

    public SystemCannedMessage(Long cannedId, String japaneseText, String vietnameseText, 
                               String indonesianText, String tagalogText, String groupType) {
        this.cannedId = cannedId;
        this.japaneseText = japaneseText;
        this.vietnameseText = vietnameseText;
        this.indonesianText = indonesianText;
        this.tagalogText = tagalogText;
        this.groupType = groupType;
    }

    public Long getCannedId() {
        return cannedId;
    }

    public void setCannedId(Long cannedId) {
        this.cannedId = cannedId;
    }

    public String getJapaneseText() {
        return japaneseText;
    }

    public void setJapaneseText(String japaneseText) {
        this.japaneseText = japaneseText;
    }

    public String getVietnameseText() {
        return vietnameseText;
    }

    public void setVietnameseText(String vietnameseText) {
        this.vietnameseText = vietnameseText;
    }

    public String getIndonesianText() {
        return indonesianText;
    }

    public void setIndonesianText(String indonesianText) {
        this.indonesianText = indonesianText;
    }

    public String getTagalogText() {
        return tagalogText;
    }

    public void setTagalogText(String tagalogText) {
        this.tagalogText = tagalogText;
    }

    public String getGroupType() {
        return groupType;
    }

    public void setGroupType(String groupType) {
        this.groupType = groupType;
    }
}
