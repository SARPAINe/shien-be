package jp.co.scft.shienbe.common.validation;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.common.exception.ResourceNotFoundException;
import jp.co.scft.shienbe.common.exception.ValidationException;
import jp.co.scft.shienbe.room.model.Room;
import jp.co.scft.shienbe.room.repository.RoomRepositoryInterface;

import java.util.List;

@ApplicationScoped
public class RoomValidator {
	@Inject
	RoomRepositoryInterface roomRepository;

	public void validateRoomNameLength(String roomName, Long maxLength) {
		if (roomName != null && maxLength != null && roomName.length() > maxLength) {
			throw new ValidationException("Room name must not exceed " + maxLength + " characters.");
		}
	}

	public void validateRoomExists(Long roomId) {
		Room room = roomRepository.findById(roomId);
		if (room == null) {
			throw new ResourceNotFoundException("Room not found");
		}
	}

    public void validateNoExistingMembersToAdd(List<Long> newMemberIds, List<Long> existingMemberIds) {
        List<Long> duplicateIds = newMemberIds.stream()
                .filter(existingMemberIds::contains)
                .toList();
        if (!duplicateIds.isEmpty()) {
            throw new ValidationException("Some users are already members of the room: " + duplicateIds);
        }
    }

    public void validateUserIsMember(Long userId, List<Long> memberIds) {
		if (!memberIds.contains(userId)) {
			throw new ValidationException("User is not a member of the room");
		}
	}

	public void validateNoDuplicateMemberId(List<Long> memberIds) {
		long uniqueCount = memberIds.stream().distinct().count();
		if (uniqueCount != memberIds.size()) {
			throw new ValidationException("Duplicate user IDs found in member list");
		}
	}

	public void validateCreatorNotInMemberIds(List<Long> memberIds, Long userId) {
		if (memberIds.contains(userId)) {
			throw new ValidationException("Creator userId should not be in the member list; it will be added automatically");
		}
	}
}
