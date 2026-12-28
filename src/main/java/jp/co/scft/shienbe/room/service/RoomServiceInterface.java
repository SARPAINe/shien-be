package jp.co.scft.shienbe.room.service;

import jp.co.scft.shienbe.room.dto.*;
import jp.co.scft.shienbe.user.dto.UserDto;

import java.util.List;

public interface RoomServiceInterface {

    List<RoomDto> getAllRoomsByUserId(int limit, int offset, Long userId);

    RoomCreateResponse createRoom(RoomCreateRequest roomCreateRequest, Long userId, Long roomNameMaxLength);

    RoomDetailsResponse getRoomById(RoomDetailsRequest roomDetailsRequest, Long userId);

    RoomUpdateResponse updateRoom(Long roomId, RoomUpdateRequest roomUpdateRequest, Long userId, Long roomNameMaxLength);

    RoomAddMembersResponse addRoomMembers(RoomAddMembersRequest roomAddMemberRequest, Long userId);

    RoomLeaveResponse leaveRoom(RoomLeaveRequest roomLeaveRequest, Long userId);

    List<UserDto> getCreateRoomCandidateUsers(Long userId);

    List<RoomMemberResponse> getRoomMembers(Long roomId, Long userId);

    List<RoomMemberResponse> getCandidateMembers(Long roomId, Long userId);
}
