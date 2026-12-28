package jp.co.scft.shienbe.room.dto;

import jp.co.scft.shienbe.room.model.Room;
import jp.co.scft.shienbe.room.model.RoomUserInfo;

import java.util.List;

public record RoomDetailsResponse(
        Long roomId,
        String roomName,
        Long memberCount,
        Long messageCount,
        Long unreadCount
) {
    public static RoomDetailsResponse from(RoomUserInfo roomUserInfo) {
        return new RoomDetailsResponse(
                roomUserInfo.getRoomId(),
                roomUserInfo.getRoomName(),
                roomUserInfo.getMemberCount(),
                roomUserInfo.getLastRoomSeq(),
                roomUserInfo.getLastRoomSeq() - roomUserInfo.getLastReadMessageRoomSeq()
        );
    }
}
