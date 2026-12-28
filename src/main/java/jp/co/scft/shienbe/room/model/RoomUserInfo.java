package jp.co.scft.shienbe.room.model;

public class RoomUserInfo {
    private Long roomId;
    private String roomName;
    private Long lastRoomSeq;
    private Long lastReadMessageRoomSeq;
    private Long memberCount;

    public RoomUserInfo() {
    }

    public RoomUserInfo(Long roomId, String roomName, Long lastRoomSeq, Long lastReadMessageRoomSeq, Long memberCount) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.lastRoomSeq = lastRoomSeq;
        this.lastReadMessageRoomSeq = lastReadMessageRoomSeq;
        this.memberCount = memberCount;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public Long getLastRoomSeq() {
        return lastRoomSeq;
    }

    public void setLastRoomSeq(Long lastRoomSeq) {
        this.lastRoomSeq = lastRoomSeq;
    }

    public Long getLastReadMessageRoomSeq() {
        return lastReadMessageRoomSeq;
    }

    public void setLastReadMessageRoomSeq(Long lastReadMessageRoomSeq) {
        this.lastReadMessageRoomSeq = lastReadMessageRoomSeq;
    }

    public Long getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(Long memberCount) {
        this.memberCount = memberCount;
    }
}
