package jp.co.scft.shienbe.room.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;
import jp.co.scft.shienbe.room.model.Room;
import jp.co.scft.shienbe.room.model.RoomMember;

import java.util.List;

public record RoomCreateRequest(
        String roomName,
        List<Long> memberIds,
        String metadata, // TODO: Need to change this to json
        String imageKey  // S3 image key for room avatar
) {

    public RoomCreateRequest {

        if (memberIds == null || memberIds.isEmpty()) {
            throw new ValidationException("Member list cannot be empty");
        }
    }

    public Room toRoomEntity(List<Long> creatorAddedMemberIds) {
        Room room = new Room();
        room.setRoomName(roomName);
        room.setMemberCount((long) creatorAddedMemberIds.size());
        room.setMetadata(metadata);
        room.setImageKey(imageKey);
        return room;
    }

    public List<RoomMember> toRoomMemberEntityList(Long roomId, List<Long> creatorAddedMemberIds) {
        return creatorAddedMemberIds.stream()
                .map(userId -> new RoomMember(userId, roomId))
                .toList();
    }
}
