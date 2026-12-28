package jp.co.scft.shienbe.room.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;
import jp.co.scft.shienbe.room.model.RoomMember;

import java.util.List;

public record RoomAddMembersRequest(
        Long roomId,
        List<Long> memberIds
) {

    public RoomAddMembersRequest {
        if (roomId == null) {
            throw new ValidationException("roomId cannot be null");
        }

        if (memberIds == null) {
            throw new ValidationException("memberIds cannot be null");
        }
    }

    public List<RoomMember> toRoomMemberEntityList(Long roomId) {
        return memberIds.stream()
                .map(userId -> new RoomMember(userId, roomId))
                .toList();
    }
}
