package jp.co.scft.shienbe.room.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jp.co.scft.shienbe.common.exception.ValidationException;
import jp.co.scft.shienbe.message.model.RoomReadOffset;
import jp.co.scft.shienbe.message.repository.MessageRepositoryInterface;
import jp.co.scft.shienbe.message.repository.RoomReadOffsetRepositoryInterface;
import jp.co.scft.shienbe.room.dto.*;
import jp.co.scft.shienbe.room.model.Room;
import jp.co.scft.shienbe.room.model.RoomInfo;
import jp.co.scft.shienbe.room.model.RoomMember;
import jp.co.scft.shienbe.room.model.RoomUserInfo;
import jp.co.scft.shienbe.room.repository.RoomMemberRepositoryInterface;
import jp.co.scft.shienbe.room.repository.RoomRepositoryInterface;
import jp.co.scft.shienbe.user.User;
import jp.co.scft.shienbe.common.validation.UserValidator;
import jp.co.scft.shienbe.common.validation.RoomValidator;
import jp.co.scft.shienbe.user.dto.UserDto;
import jp.co.scft.shienbe.user.repository.UserRepositoryInterface;
import jp.co.scft.shienbe.websocket.ChatEventHandler;
import jp.co.scft.shienbe.websocket.dto.WebSocketMessagePayload;
import jp.co.scft.shienbe.user.service.UserImageService;

import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class RoomService implements RoomServiceInterface {

    @Inject
    RoomRepositoryInterface roomRepository;

    @Inject
    RoomMemberRepositoryInterface roomMemberRepository;

    @Inject
    UserRepositoryInterface userRepository;

    @Inject
    RoomReadOffsetRepositoryInterface roomReadOffsetRepository;

    @Inject
    MessageRepositoryInterface messageRepository;

    @Inject
    RoomEventServiceInterface roomEventService;

    @Inject
    ChatEventHandler chatEventHandler;

    @Inject
    UserValidator userValidator;

    @Inject
    RoomValidator roomValidator;

    @Inject
    UserImageService userImageService;

    @Inject
    RoomImageService roomImageService;

    @Override
    @Transactional
    public List<RoomDto> getAllRoomsByUserId(int limit, int offset, Long userId) {
        userValidator.validateUsersExistOrActive(List.of(userId));

        Optional<User> user = userRepository.findById(userId);
        String nativeLang = user.get().getNativeLanguage();
        List<RoomInfo> rooms = roomRepository.findAllRoomInfoByUserId(limit, offset, userId, nativeLang);
        
        // Auto-refresh room avatar presigned URLs if needed
        rooms = rooms.stream()
            .map(roomInfo -> {
                if (roomInfo.getPresignedUrl() != null && !roomInfo.getPresignedUrl().trim().isEmpty()) {
                    // Check if refresh is needed FIRST, then refresh
                    if (roomImageService.needsPresignedUrlRefresh(roomInfo)) {
                        return roomImageService.refreshPresignedUrlForRoom(roomInfo);
                    }
                }
                return roomInfo;
            })
            .collect(Collectors.toList());
        
        return rooms.stream()
            .map(RoomDto::from)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public RoomCreateResponse createRoom(RoomCreateRequest roomCreateRequest, Long userId, Long roomNameMaxLength) {
        List<Long> memberIds = roomCreateRequest.memberIds();
        userValidator.validateUsersExistOrActive(List.of(userId));
        userValidator.validateUsersExistOrActive(memberIds);
        roomValidator.validateCreatorNotInMemberIds(memberIds, userId);
        roomValidator.validateNoDuplicateMemberId(memberIds);
        roomValidator.validateRoomNameLength(roomCreateRequest.roomName(), roomNameMaxLength);

        List<Long> userAppendedMemberIds = new ArrayList<>(memberIds);
        userAppendedMemberIds.add(userId);

        Room room = roomCreateRequest.toRoomEntity(userAppendedMemberIds);

        if (room.getRoomName() == null || room.getRoomName().trim().isEmpty()) {
            List<User> users = userRepository.findNameByIds(userAppendedMemberIds);
            room.setRoomName(generateRoomNameFromUsers(users, roomNameMaxLength));
        }

        Long roomId = roomRepository.create(room);

        List<RoomMember> roomMembers = roomCreateRequest.toRoomMemberEntityList(roomId, userAppendedMemberIds);
        int inserted = roomMemberRepository.addRoomMembers(roomMembers); // TODO: use a proper exception handling here (might need to create one)

        Room savedRoom = roomRepository.findById(roomId);

        // If room has an image key, generate presigned URL
        if (savedRoom.getImageKey() != null && !savedRoom.getImageKey().trim().isEmpty()) {
            savedRoom = roomImageService.updateRoomAvatarPresignedUrl(savedRoom);
        }

        // Batch insert RoomReadOffset for all members with 0L as messageRoomSeq
        batchInsertRoomReadOffsets(roomId, userAppendedMemberIds, 0L);

        RoomEventDto roomEvent = roomEventService.createUserAddedEvent(roomId, userId, memberIds);

        // Add all members (including creator) to WebSocket room if they have active connections
        List<String> memberIdStrings = userAppendedMemberIds.stream()
                .map(String::valueOf)
                .collect(Collectors.toList());

        chatEventHandler.handleCreateRoom(String.valueOf(userId),String.valueOf(roomId), memberIdStrings);

        // Broadcast room event to all connected members
        chatEventHandler.broadcastRoomEvent(roomId, roomEvent, savedRoom.getMemberCount().intValue());

        return RoomCreateResponse.from(savedRoom);
    }

    @Override
    public RoomDetailsResponse getRoomById(RoomDetailsRequest roomDetailsRequest, Long userId) {
        Long roomId = roomDetailsRequest.roomId();

        // Validate room and user
        userValidator.validateUsersExistOrActive(List.of(userId));
        roomValidator.validateRoomExists(roomId);
        List<Long> memberIds = roomMemberRepository.findActiveMemberIdsByRoomId(roomId);
        roomValidator.validateUserIsMember(userId, memberIds);

        RoomUserInfo roomUserInfo = roomRepository.findRoomUserInfo(roomId, userId);

        return RoomDetailsResponse.from(roomUserInfo);
    }

    @Override
    @Transactional
    public RoomUpdateResponse updateRoom(Long roomId, RoomUpdateRequest roomUpdateRequest, Long userId, Long roomNameMaxLength) {

        userValidator.validateUsersExistOrActive(List.of(userId));
        roomValidator.validateRoomExists(roomId);
        List<Long> memberIds = roomMemberRepository.findActiveMemberIdsByRoomId(roomId);
        roomValidator.validateUserIsMember(userId, memberIds);
        roomValidator.validateRoomNameLength(roomUpdateRequest.roomName(), roomNameMaxLength);

        Room existingRoom = roomRepository.findById(roomId);

        if (roomUpdateRequest.roomName() != null) {
            existingRoom.setRoomName(roomUpdateRequest.roomName());
        }

        if (roomUpdateRequest.metadata() != null) {
            existingRoom.setMetadata(roomUpdateRequest.metadata());
        }

        Room updatedRoom = roomRepository.updateRoom(existingRoom);

        // Create room event and broadcast via WebSocket if room name was updated
        if (roomUpdateRequest.roomName() != null) {
            RoomEventDto roomEvent = roomEventService.createRoomUpdateEvent(roomId, userId, roomUpdateRequest.roomName());
            chatEventHandler.broadcastRoomEvent(roomId, roomEvent, updatedRoom.getMemberCount().intValue(), updatedRoom.getRoomName());
        }

        return RoomUpdateResponse.from(updatedRoom);
    }

    @Override
    public RoomAddMembersResponse addRoomMembers(RoomAddMembersRequest roomAddMemberRequest, Long userId) {
        // Call transactional method and get both response and event
        AddMembersResult result = addRoomMembersTransactional(roomAddMemberRequest, userId);

        RoomAddMembersResponse roomAddMembersResponse = result.response();
        RoomEventDto roomEvent = result.roomEvent();
        
        // Send WebSocket events AFTER transaction completes
        sendRoomMemberAddedEvents(roomAddMembersResponse.roomId(), userId, roomAddMembersResponse.addedMembers(),
                                  roomAddMembersResponse.memberCount(), roomEvent);
        
        return roomAddMembersResponse;
    }

    @Transactional
    AddMembersResult addRoomMembersTransactional(RoomAddMembersRequest roomAddMemberRequest, Long userId) {

        Long roomId = roomAddMemberRequest.roomId();
        List<Long> memberIds = roomAddMemberRequest.memberIds();

        userValidator.validateUsersExistOrActive(List.of(userId));
        roomValidator.validateRoomExists(roomId);
        roomValidator.validateNoDuplicateMemberId(memberIds);
        userValidator.validateUsersExist(memberIds);
        userValidator.validateUsersAreActive(memberIds);

        List<Long> existingMemberIds = roomMemberRepository.findActiveMemberIdsByRoomId(roomId);
        roomValidator.validateUserIsMember(userId, existingMemberIds);
        roomValidator.validateNoExistingMembersToAdd(memberIds, existingMemberIds);

        List<RoomMember> roomMembers = roomAddMemberRequest.toRoomMemberEntityList(roomId);
        int inserted = roomMemberRepository.addRoomMembers(roomMembers); // TODO: use a proper exception handling here (might need to create one)

        Room room = roomRepository.findById(roomId);
        room.setMemberCount(room.getMemberCount() + memberIds.size());
        Room updatedRoom = roomRepository.updateRoom(room); // TODO: use proper exception handling (for db)

        // Batch insert RoomReadOffset for all members with 0L as messageRoomSeq
        batchInsertRoomReadOffsets(roomId, memberIds, room.getLastRoomSeq());

        // Create room event inside transaction (DB operation)
        RoomEventDto roomEvent = roomEventService.createUserAddedEvent(roomId, userId, memberIds);

        RoomAddMembersResponse response = RoomAddMembersResponse.from(roomId, memberIds, updatedRoom.getMemberCount());
        return new AddMembersResult(response, roomEvent);
    }

    private void sendRoomMemberAddedEvents(Long roomId, Long addedBy, List<Long> memberIds, Long memberCount, RoomEventDto roomEvent) {
        // Add users to WebSocket room if they have active connections
        List<String> memberIdStrings = memberIds.stream()
                .map(String::valueOf)
                .collect(Collectors.toList());
        chatEventHandler.handleAddUsersToRoom(String.valueOf(roomId), memberIdStrings);

        // Send room info to newly added users so their room list can update
        for (Long memberId : memberIds) {
            WebSocketMessagePayload payload = new WebSocketMessagePayload(
                WebSocketMessagePayload.MessageType.ROOM_INFO,
                String.valueOf(roomId),
                null,
                null,
                String.format("You have been added to room %s", roomId),
                System.currentTimeMillis(),
                null,
                null,
                null,
                null,
                Map.of(
                    "action", "ROOM_JOINED",
                    "roomId", roomId,
                    "addedBy", addedBy
                )
            );
            chatEventHandler.sendToUser(String.valueOf(memberId), payload);
        }

        // Broadcast room event via WebSocket to existing members
        chatEventHandler.broadcastRoomEvent(roomId, roomEvent, memberCount.intValue());
    }

    // Helper record to hold both response and event
    private record AddMembersResult(RoomAddMembersResponse response, RoomEventDto roomEvent) {}

    @Override
    @Transactional
    public RoomLeaveResponse leaveRoom(RoomLeaveRequest roomLeaveRequest, Long userId) {

        Long roomId = roomLeaveRequest.roomId();

        userValidator.validateUsersExistOrActive(List.of(userId));
        roomValidator.validateRoomExists(roomId);

        List<Long> memberIds = roomMemberRepository.findActiveMemberIdsByRoomId(roomId);
        roomValidator.validateUserIsMember(userId, memberIds);

        int leaveMember = roomMemberRepository.leaveRoom(roomId, userId); // TODO: Need to provide proper exception handling

        int deletedOffsets = roomReadOffsetRepository.delete(roomId, userId);

        if (leaveMember == 0) {
            throw new ValidationException("Room not found or already left");
        }

        Room room = roomRepository.findById(roomId);
        if(room.getMemberCount()==1){
            softDeleteAllMessage(roomId);
        }
        room.setMemberCount(room.getMemberCount() - 1);
        Room updatedRoom = roomRepository.updateRoom(room); // TODO: use proper exception handling (for db)

        // Remove user from WebSocket room so they don't receive further broadcasts
        chatEventHandler.handleLeaveRooms(String.valueOf(userId), Set.of(String.valueOf(roomId)));

        // Create room event and broadcast via WebSocket
        RoomEventDto roomEvent = roomEventService.createUserLeftEvent(roomId, userId);
        chatEventHandler.broadcastRoomEvent(roomId, roomEvent, updatedRoom.getMemberCount().intValue());

        return RoomLeaveResponse.from(roomId, userId);
    }

    @Override
    public List<UserDto> getCreateRoomCandidateUsers(Long userId) {
        userValidator.validateUsersExistOrActive(List.of(userId));
        List<User> users = userRepository.getCreateRoomCandidateUsers(userId);
        
        // Refresh presigned URLs for users if needed
        users = users.stream()
                .map(user -> {
                    if (userImageService.needsPresignedUrlRefresh(user)) {
                        return userImageService.generatePresignedUrlForAvatar(user);
                    }
                    return user;
                })
                .collect(Collectors.toList());
        
        return users.stream()
                .map(UserDto::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<RoomMemberResponse> getRoomMembers(Long roomId, Long userId) {
        userValidator.validateUsersExistOrActive(List.of(userId));
        roomValidator.validateRoomExists(roomId);
        List<Long> memberIds = roomMemberRepository.findActiveMemberIdsByRoomId(roomId);
        roomValidator.validateUserIsMember(userId, memberIds);

        List<User> roomMembers = userRepository.findUsersByIds(memberIds);
        
        // Refresh presigned URLs for users if needed
        roomMembers = roomMembers.stream()
                .map(user -> {
                    if (userImageService.needsPresignedUrlRefresh(user)) {
                        return userImageService.generatePresignedUrlForAvatar(user);
                    }
                    return user;
                })
                .collect(Collectors.toList());
        
        List<User> roomMembersWithCurrentUserAtFront = moveCurrentUserToFront(roomMembers, userId);
        return roomMembersWithCurrentUserAtFront.stream()
            .map(RoomMemberResponse::from)
            .collect(Collectors.toList());
    }

    private List<User> moveCurrentUserToFront(List<User> users, Long userId) {
        if (users == null || users.isEmpty()) return users;

        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserId().equals(userId)) {
                if (i > 0) {
                    users.add(0, users.remove(i));
                }
                return users;
            }
        }
        return users; // not found
    }

    @Override
    public List<RoomMemberResponse> getCandidateMembers(Long roomId, Long userId) {
        userValidator.validateUsersExistOrActive(List.of(userId));
        roomValidator.validateRoomExists(roomId);
        List<Long> roomMemberIds = roomMemberRepository.findActiveMemberIdsByRoomId(roomId);
        roomValidator.validateUserIsMember(userId, roomMemberIds);

        List<User> candidateUsers = userRepository.findActiveUsersExcludingIds(roomMemberIds);
        
        // Refresh presigned URLs for users if needed
        candidateUsers = candidateUsers.stream()
                .map(user -> {
                    if (userImageService.needsPresignedUrlRefresh(user)) {
                        return userImageService.generatePresignedUrlForAvatar(user);
                    }
                    return user;
                })
                .collect(Collectors.toList());

        return candidateUsers.stream()
                .map(RoomMemberResponse::from)
                .collect(Collectors.toList());
    }

    private String generateRoomNameFromUsers(List<User> users, Long roomNameMaxLength) {
        String name = users.stream()
            .map(user -> user.getFirstName() + " " + user.getLastName())
            .collect(Collectors.joining(", "));
        if (name.length() > roomNameMaxLength) {
            return name.substring(0, roomNameMaxLength.intValue());
        }
        return name;
    }

    private void batchInsertRoomReadOffsets(Long roomId, List<Long> userIds, Long lastReadMessageRoomSeq) {
        List<RoomReadOffset> roomReadOffsets = userIds.stream()
                .map(uid -> new RoomReadOffset(roomId, uid, lastReadMessageRoomSeq))
                .toList();
        roomReadOffsetRepository.batchInsert(roomReadOffsets);
    }

    /**
     * Soft delete all messages in a room when the last member leaves.
     * This is called when room member count reaches 1 (only the leaving member remains).
     *
     * @param roomId The ID of the room whose messages should be soft deleted
     */
    private void softDeleteAllMessage(Long roomId) {
        String deletedText = "このメッセージは削除されました";
        messageRepository.softDeleteAllByRoomId(roomId, deletedText);
    }

}
