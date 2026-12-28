package jp.co.scft.shienbe.room.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jp.co.scft.shienbe.common.validation.RoomValidator;
import jp.co.scft.shienbe.common.validation.UserValidator;
import jp.co.scft.shienbe.room.dto.RoomEventDto;
import jp.co.scft.shienbe.room.model.RoomEvent;
import jp.co.scft.shienbe.room.constants.RoomEventType;
import jp.co.scft.shienbe.room.repository.RoomEventRepositoryInterface;
import jp.co.scft.shienbe.room.repository.RoomMemberRepositoryInterface;
import jp.co.scft.shienbe.user.User;
import jp.co.scft.shienbe.user.repository.UserRepositoryInterface;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class RoomEventService implements RoomEventServiceInterface {

    @Inject
    RoomEventRepositoryInterface roomEventRepository;

    @Inject
    UserRepositoryInterface userRepository;

    @Inject
    RoomMemberRepositoryInterface roomMemberRepository;

    @Inject
    UserValidator userValidator;

    @Inject
    RoomValidator roomValidator;

    @Override
    @Transactional
    public RoomEventDto createUserAddedEvent(Long roomId, Long adderUserId, List<Long> addedUserIds) {
        // Validate room and users exist
        roomValidator.validateRoomExists(roomId);
        userValidator.validateUsersExistOrActive(List.of(adderUserId));
        userValidator.validateUsersExist(addedUserIds);

        // Find latest message ID in the room
        Long afterMessageId = roomEventRepository.findLatestMessageIdByRoomId(roomId);

        if(afterMessageId == null) {
            afterMessageId = 0L;
        }

        // Generate human-readable event text
        String eventText = generateUserAddedEventText(adderUserId, addedUserIds);

        // Create and save the room event
        RoomEvent roomEvent = new RoomEvent(roomId, afterMessageId, RoomEventType.MEMBER_ADDED, eventText);
        Long eventId = roomEventRepository.create(roomEvent);
        roomEvent.setEventId(eventId);

        return RoomEventDto.from(roomEvent);
    }

    @Override
    @Transactional
    public RoomEventDto createUserLeftEvent(Long roomId, Long userId) {
        // Validate room and user exist
        roomValidator.validateRoomExists(roomId);
        userValidator.validateUsersExistOrActive(List.of(userId));

        // Find latest message ID in the room
        Long afterMessageId = roomEventRepository.findLatestMessageIdByRoomId(roomId);

        if(afterMessageId == null) {
            afterMessageId = 0L;
        }

        // Generate human-readable event text
        String eventText = generateUserLeftEventText(userId);

        // Create and save the room event
        RoomEvent roomEvent = new RoomEvent(roomId, afterMessageId, RoomEventType.MEMBER_LEFT, eventText);
        Long eventId = roomEventRepository.create(roomEvent);
        roomEvent.setEventId(eventId);

        return RoomEventDto.from(roomEvent);
    }

    @Override
    @Transactional
    public RoomEventDto createRoomUpdateEvent(Long roomId, Long userId, String newRoomName) {
        // Validate room and user exist
        roomValidator.validateRoomExists(roomId);
        userValidator.validateUsersExistOrActive(List.of(userId));

        // Find latest message ID in the room
        Long afterMessageId = roomEventRepository.findLatestMessageIdByRoomId(roomId);

        if(afterMessageId == null) {
            afterMessageId = 0L;
        }

        // Generate human-readable event text
        String eventText = generateRoomUpdateEventText(userId, newRoomName);

        // Create and save the room event
        RoomEvent roomEvent = new RoomEvent(roomId, afterMessageId, RoomEventType.ROOM_NAME_UPDATED, eventText);
        Long eventId = roomEventRepository.create(roomEvent);
        roomEvent.setEventId(eventId);

        return RoomEventDto.from(roomEvent);
    }

    @Override
    public List<RoomEventDto> findEventsByMessageRange(Long roomId, Long minMessageId, Long maxMessageId, Long userId) {
        // Validate user and room
        userValidator.validateUsersExistOrActive(List.of(userId));
        roomValidator.validateRoomExists(roomId);

        // Validate user is a member of the room
        List<Long> memberIds = roomMemberRepository.findActiveMemberIdsByRoomId(roomId);
        roomValidator.validateUserIsMember(userId, memberIds);

        // Fetch events
        List<RoomEvent> events = roomEventRepository.findByRoomIdAndMessageRange(roomId, minMessageId, maxMessageId);

        return events.stream()
                .map(RoomEventDto::from)
                .collect(Collectors.toList());
    }

    /**
     * Generate event text for user added event
     * Format: "User A added User B, User C"
     */
    private String generateUserAddedEventText(Long adderUserId, List<Long> addedUserIds) {
        // Get adder user info
        User adderUser = userRepository.findById(adderUserId)
                .orElseThrow(() -> new RuntimeException("User not found: " + adderUserId));
        String adderName = formatUserName(adderUser);

        // Get added users info
        List<User> addedUsers = userRepository.findUsersByIds(addedUserIds);
        String addedNames = addedUsers.stream()
                .map(this::formatUserName)
                .collect(Collectors.joining(" 、 "));

        return RoomEventType.MEMBER_ADDED.formatMessage(Map.of(
                "inviter", adderName,
                "invitees", addedNames
        ));
    }

    /**
     * Generate event text for user left event
     * Format: "User A left the room"
     */
    private String generateUserLeftEventText(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        String userName = formatUserName(user);

        return RoomEventType.MEMBER_LEFT.formatMessage(Map.of(
                "user", userName
        ));
    }

    /**
     * Generate event text for room update event
     * Format: "User A updated the room name to New Room Name"
     */
    private String generateRoomUpdateEventText(Long userId, String newRoomName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        String userName = formatUserName(user);

        return RoomEventType.ROOM_NAME_UPDATED.formatMessage(Map.of(
                "user", userName,
                "newRoomName", newRoomName
        ));
    }

    /**
     * Format user name (firstName + lastName)
     */
    private String formatUserName(User user) {
        String firstName = user.getFirstName() != null ? user.getFirstName() : "";
        String lastName = user.getLastName() != null ? user.getLastName() : "";
        return (firstName + " " + lastName).trim();
    }
}

