package jp.co.scft.shienbe.room.dto;

import java.util.List;

public record RoomAddMembersResponse(
        Long roomId,
        List<Long> addedMembers,
        Long memberCount
) {
    public static RoomAddMembersResponse from(Long roomId, List<Long> addedMemberIds, Long memberCount) {
        return new RoomAddMembersResponse(
                roomId,
                addedMemberIds,
                memberCount);
    }
}
