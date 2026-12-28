package jp.co.scft.shienbe.message.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jp.co.scft.shienbe.common.exception.ValidationException;
import jp.co.scft.shienbe.common.validation.MessageValidator;
import jp.co.scft.shienbe.common.validation.RoomValidator;
import jp.co.scft.shienbe.common.validation.UserValidator;
import jp.co.scft.shienbe.message.dto.*;
import jp.co.scft.shienbe.message.model.*;
import jp.co.scft.shienbe.message.repository.MessageRepositoryInterface;
import jp.co.scft.shienbe.message.model.LastNonDeletedMessage;
import jp.co.scft.shienbe.message.repository.MessageTranslationRepositoryInterface;
import jp.co.scft.shienbe.message.repository.RoomReadOffsetRepositoryInterface;
import jp.co.scft.shienbe.room.model.Room;
import jp.co.scft.shienbe.room.repository.RoomMemberRepositoryInterface;
import jp.co.scft.shienbe.room.repository.RoomRepositoryInterface;
import jp.co.scft.shienbe.s3.config.S3Config;
import jp.co.scft.shienbe.user.User;
import jp.co.scft.shienbe.user.service.UserImageService;
import jp.co.scft.shienbe.user.repository.UserRepositoryInterface;
import jp.co.scft.shienbe.websocket.ChatEventHandler;
import org.jboss.logging.Logger;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class MessageService implements MessageServiceInterface {

    @Inject
    Logger logger;

    @Inject
    MessageRepositoryInterface messageRepository;

    @Inject
    MessageTranslationRepositoryInterface messageTranslationRepository;

    @Inject
    RoomRepositoryInterface roomRepository;

    @Inject
    RoomMemberRepositoryInterface roomMemberRepository;

    @Inject
    RoomReadOffsetRepositoryInterface roomReadOffsetRepository;

    @Inject
    UserValidator userValidator;

    @Inject
    RoomValidator roomValidator;

    @Inject
    MessageValidator messageValidator;

    @Inject
    MessageImageService messageImageService;

    @Inject
    UserImageService userImageService;

    @Inject
    UserRepositoryInterface userRepository;

    @Inject
    S3Config s3Config;

    @Inject
    ChatEventHandler chatEventHandler;

    @Override
    @Transactional
    public MessageDto createMessage(MessageCreateRequest request, Long senderUserId) {
        // Validate request
        if (request.roomId() == null) {
            throw new ValidationException("Room ID is required");
        }

        // Validate that either message body or images are present
        boolean hasText = request.body() != null && !request.body().trim().isEmpty();
        boolean hasImages = request.imageKeys() != null && !request.imageKeys().isEmpty();

        if (!hasText && !hasImages) {
            throw new ValidationException("Message content or images are required");
        }

        // Get room to verify it exists and get current sequence
        Room room = roomRepository.findById(request.roomId());
        if (room == null) {
            throw new ValidationException("Room not found: " + request.roomId());
        }
        
        // Validate that sender is a member of the room
        List<Long> memberIds = roomMemberRepository.findActiveMemberIdsByRoomId(request.roomId());
        roomValidator.validateUserIsMember(senderUserId, memberIds);

        // Calculate next room sequence
        Long nextRoomSeq = (room.getLastRoomSeq() != null ? room.getLastRoomSeq() : 0L) + 1;

        // Create message
        Message message = new Message();
        message.setRoomId(request.roomId());
        message.setRoomSeq(nextRoomSeq);
        message.setSenderUserId(senderUserId);
        message.setBody(request.body());
        message.setMetadata(request.metadata());
        message.setIsDeleted(false);

        // Insert message and get generated ID
        Long messageId = messageRepository.create(message);
        logger.infof("Created message ID: %d in room: %d", messageId, request.roomId());

        // Create message translation for sender's language (only if there's text content)
        if (request.senderLanguage() != null && !request.senderLanguage().isEmpty()
                && request.body() != null && !request.body().trim().isEmpty()) {
            MessageTranslation translation = new MessageTranslation();
            translation.setMessageId(messageId);

            // Set the appropriate language field based on sender's language
            switch (request.senderLanguage().toLowerCase()) {
                case "ja":
                    translation.setJapaneseText(request.body());
                    break;
                case "vi":
                    translation.setVietnameseText(request.body());
                    break;
                case "id":
                    translation.setIndonesianText(request.body());
                    break;
                case "tl":
                    translation.setTagalogText(request.body());
                    break;
                default:
                    logger.warnf("Unknown sender language: %s, defaulting to Japanese", request.senderLanguage());
                    translation.setJapaneseText(request.body());
            }

            messageTranslationRepository.create(translation);
            logger.infof("Created message translation for message ID: %d in language: %s", messageId,
                    request.senderLanguage());
        }

        // Update room statistics
        room.setLastMessageId(messageId);
        room.setLastMessageAt(LocalDateTime.ofInstant(Instant.now(), ZoneOffset.UTC));
        room.setLastRoomSeq(nextRoomSeq);
        room.setMessageCount((room.getMessageCount() != null ? room.getMessageCount() : 0L) + 1);

        roomRepository.updateRoom(room);
        logger.infof("Updated room %d: lastMessageId=%d, lastRoomSeq=%d, messageCount=%d",
                room.getRoomId(), messageId, nextRoomSeq, room.getMessageCount());
        RoomReadOffset roomReadOffset=new RoomReadOffset(request.roomId(),senderUserId,nextRoomSeq);
        roomReadOffsetRepository.update(roomReadOffset);
        // Return the created message with user information
        return messageRepository.findById(messageId);
    }

    @Override
    public List<MessageDto> getMessagesByRoomId(Long roomId, int limit, int offset, Long userId) {
        roomValidator.validateRoomExists(roomId);
        userValidator.validateUsersExistOrActive(List.of(userId));
        
        // Validate that user is a member of the room
        List<Long> memberIds = roomMemberRepository.findActiveMemberIdsByRoomId(roomId);
        roomValidator.validateUserIsMember(userId, memberIds);

        List<MessageInfo> messageInfos = messageRepository.findByRoomId(roomId, limit, offset);

        // Set messageSeen to null for messages where senderUserId != userId
        if (messageInfos != null) {
            for (MessageInfo msgInfo : messageInfos) {
                if (msgInfo.getSenderUserId() != null && !msgInfo.getSenderUserId().equals(userId)) {
                    msgInfo.setMessageSeen(null);
                }
            }
        }

        // Transform messages to include fresh presigned URLs
        // getMessageImages() automatically checks expiration and refreshes if needed
        return messageInfos.stream()
                .map(messageInfo -> {
                    // If message is deleted, hide content (translations and images)
                    boolean isDeleted = messageInfo.getIsDeleted() != null && messageInfo.getIsDeleted() == 1;
                    
                    // Get images with fresh presigned URLs (auto-refreshed if expired)
                    // If deleted, return empty list
                    List<String> imageUrls;
                    if (isDeleted) {
                        imageUrls = Collections.emptyList();
                    } else {
                        List<MessageImageDto> imageDetails = messageImageService.getMessageImages(messageInfo.getMessageId());
                        imageUrls = imageDetails.stream()
                                .map(MessageImageDto::presignedUrl)
                                .toList();
                    }

                    // Check and refresh user avatar presigned URL if needed
                    String avatarUrl = messageInfo.getAvatarUrl();
                    if (needsAvatarUrlRefresh(messageInfo)) {
                        avatarUrl = refreshUserAvatarUrl(messageInfo);
                    }

                    // Convert MessageInfo to MessageDto
                    MessageDto baseDto = MessageDto.fromMessageInfo(messageInfo);

                    // If message is deleted, clear all translation texts
                    MessageBodyDto body = baseDto.body();
                    if (isDeleted) {
                        body = new MessageBodyDto(null, null, null, null);
                    }

                    // Create new MessageDto with fresh image URLs and avatar URL
                    return new MessageDto(
                            baseDto.messageId(),
                            baseDto.roomId(),
                            baseDto.roomSeq(),
                            baseDto.senderUserId(),
                            baseDto.firstName(),
                            baseDto.lastName(),
                            avatarUrl,
                            baseDto.messageSeen(),
                            baseDto.senderLanguage(),
                            body,
                            baseDto.metadata(),
                            baseDto.isDeleted(),
                            baseDto.deletedText(),
                            baseDto.createdAt(),
                            imageUrls);
                })
                .toList();
    }

    @Override
    @Transactional
    public MessageDeleteResponse deleteMessage(Long messageId, Long userId) {
        if (messageId == null) {
            throw new ValidationException("Message ID is required");
        }

        // Get message to verify ownership
        MessageDto message = messageRepository.findById(messageId);
        if (message == null) {
            throw new ValidationException("Message not found: " + messageId);
        }

        // Verify user is a member of the room
        List<Long> memberIds = roomMemberRepository.findActiveMemberIdsByRoomId(message.roomId());
        roomValidator.validateUserIsMember(userId, memberIds);

        // Verify user owns the message
        if (!message.senderUserId().equals(userId)) {
            throw new ValidationException("You can only delete your own messages");
        }

        // Get user information to create deleted text
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("User not found: " + userId));

        // Generate deleted text using user's first and last name
        String deletedText = user.getFirstName() + " " + user.getLastName() + " がメッセージを削除しました";

        // Soft delete the message with deleted text
        int deleted = messageRepository.softDelete(messageId, deletedText);

        // Get room to update metadata if needed
        Room room = roomRepository.findById(message.roomId());
        if (room != null) {
            // Recompute room's last message metadata if this was the last message
            updateRoomLastMessageOnDelete(message, room);
            // Persist the room changes
            roomRepository.updateRoom(room);
        }

        MessageDeleteResponse response = new MessageDeleteResponse(deletedText, messageId, message.roomId());

        // Broadcast MESSAGE_DELETE event to all room members via WebSocket
        chatEventHandler.broadcastMessageDelete(
            response.getRoomId(),
            response.getDeletedText(),
            response.getMessageId()
        );

        return response;
    }

    @Override
    @Transactional
    public MessageTranslationDto createOrUpdateTranslation(Long messageId, MessageTranslationRequest request) {
        // Verify message exists
        MessageDto message = messageRepository.findById(messageId);
        if (message == null) {
            throw new IllegalArgumentException("Message not found with ID: " + messageId);
        }

        // Create or update translation
        MessageTranslation translation = new MessageTranslation();
        translation.setMessageId(messageId);
        translation.setJapaneseText(request.japaneseText());
        translation.setVietnameseText(request.vietnameseText());
        translation.setIndonesianText(request.indonesianText());
        translation.setTagalogText(request.tagalogText());

        Long translationId = messageTranslationRepository.upsert(translation);
        logger.infof("Created/Updated translation ID: %d for message ID: %d", translationId, messageId);

        // Fetch and return the complete translation
        MessageTranslation savedTranslation = messageTranslationRepository.findByMessageId(messageId);
        return new MessageTranslationDto(
                savedTranslation.getTranslationId(),
                savedTranslation.getMessageId(),
                savedTranslation.getJapaneseText(),
                savedTranslation.getVietnameseText(),
                savedTranslation.getIndonesianText(),
                savedTranslation.getTagalogText());
    }

    @Override
    public MessageTranslationDto getTranslation(Long messageId) {
        MessageTranslation translation = messageTranslationRepository.findByMessageId(messageId);
        if (translation == null) {
            return null;
        }

        return new MessageTranslationDto(
                translation.getTranslationId(),
                translation.getMessageId(),
                translation.getJapaneseText(),
                translation.getVietnameseText(),
                translation.getIndonesianText(),
                translation.getTagalogText());
    }

    @Override
    public MessageMarkReadResponse markMessageAsRead(MessageMarkReadRequest messageMarkReadRequest, Long userId) {
        userValidator.validateUsersExistOrActive(List.of(userId));
        roomValidator.validateRoomExists(messageMarkReadRequest.roomId());
        messageValidator.validateMarkReadRequest(messageMarkReadRequest, roomRepository);

        RoomReadOffset roomReadOffset = MessageMarkReadRequest.toEntity(messageMarkReadRequest, userId);
        int updated = roomReadOffsetRepository.update(roomReadOffset);
        RoomReadOffset updatedRoomReadOffset = roomReadOffsetRepository
                .findByRoomIdAndUserId(roomReadOffset.getRoomId(), userId);
        return MessageMarkReadResponse.from(updatedRoomReadOffset);
    }

    @Override
    public List<RoomMemberReadStatusResponse> getRoomMembersWithReadStatus(Long roomId, Long messageRoomSeq,
            Long userId) {
        userValidator.validateUsersExistOrActive(List.of(userId));
        roomValidator.validateRoomExists(roomId);
        List<Long> memberIds = roomMemberRepository.findActiveMemberIdsByRoomId(roomId);
        roomValidator.validateUserIsMember(userId, memberIds);
        messageValidator.validateMessageBelongsToCurrentUser(messageRoomSeq, roomId, userId, messageRepository);

        List<MemberLastReadMessageSeq> membersWithLastReadMessageSeq = messageRepository
                .findActiveRoomMembersWithLastReadMessageSeq(roomId);

        // Refresh presigned URLs for members if needed
        membersWithLastReadMessageSeq = membersWithLastReadMessageSeq.stream()
                .map(member -> {
                    if (needsPresignedUrlRefresh(member)) {
                        return refreshPresignedUrlForMember(member);
                    }
                    return member;
                })
                .collect(Collectors.toList());
        
        List<MemberLastReadMessageSeq> membersWithCurrentUserAtFront = moveCurrentUserToFront(
                membersWithLastReadMessageSeq, userId);

        return membersWithCurrentUserAtFront.stream()
                .map(member -> RoomMemberReadStatusResponse.from(member, messageRoomSeq))
                .toList();
    }

    private boolean needsPresignedUrlRefresh(MemberLastReadMessageSeq member) {
        if (member == null || member.getImageKey() == null || member.getImageKey().trim().isEmpty()) {
            return false;
        }

        if (member.getPresignedUrlExpiresAt() == null) {
            return true;
        }

        // Refresh before expiry (buffer time from config)
        Integer bufferMinutes = s3Config.getPresignedUrlRefreshBufferMinutes();
        LocalDateTime refreshThreshold = LocalDateTime.ofInstant(Instant.now(), ZoneOffset.UTC).plusMinutes(bufferMinutes);

        return member.getPresignedUrlExpiresAt().isBefore(refreshThreshold);
    }

    private MemberLastReadMessageSeq refreshPresignedUrlForMember(MemberLastReadMessageSeq member) {
        try {
            // Fetch the full User entity
            User user = userRepository.findById(member.getUserId()).orElse(null);
            if (user != null) {
                // Refresh the presigned URL
                user = userImageService.generatePresignedUrlForAvatar(user);
                // Update the member object with refreshed URL and expiry
                member.setAvatarUrl(user.getAvatarUrl());
                member.setPresignedUrlExpiresAt(user.getPresignedUrlExpiresAt());
            }
        } catch (Exception e) {
            logger.errorf(e, "Failed to refresh presigned URL for member: userId=%d", member.getUserId());
        }
        return member;
    }

    private List<MemberLastReadMessageSeq> moveCurrentUserToFront(List<MemberLastReadMessageSeq> members, Long userId) {
        if (members == null || members.isEmpty())
            return members;

        for (int i = 0; i < members.size(); i++) {
            if (members.get(i).getUserId().equals(userId)) {
                if (i > 0) {
                    members.add(0, members.remove(i));
                }
                return members;
            }
        }
        return members; // not found
    }

    
    private boolean needsAvatarUrlRefresh(MessageInfo messageInfo) {
        // If no sender user or no avatar URL, no need to refresh
        if (messageInfo.getSenderUserId() == null || messageInfo.getAvatarUrl() == null || messageInfo.getAvatarUrl().trim().isEmpty()) {
            return false;
        }

        // If presigned URL expiry is null, it needs refresh
        if (messageInfo.getPresignedUrlExpiresAt() == null) {
            return true;
        }

        // Refresh before expiry (buffer time from config)
        Integer bufferMinutes = s3Config.getPresignedUrlRefreshBufferMinutes();
        LocalDateTime refreshThreshold = LocalDateTime.ofInstant(Instant.now(), ZoneOffset.UTC).plusMinutes(bufferMinutes);
        
        // If the URL expires within the next minute (or already expired), refresh it
        return messageInfo.getPresignedUrlExpiresAt().isBefore(refreshThreshold);
    }

    /**
     * Refresh user avatar presigned URL by fetching full User entity and regenerating URL
     */
    private String refreshUserAvatarUrl(MessageInfo messageInfo) {
        try {
            // Fetch the full User entity
            User user = userRepository.findById(messageInfo.getSenderUserId()).orElse(null);
            if (user != null && user.getImageKey() != null && !user.getImageKey().trim().isEmpty()) {
                // Refresh the presigned URL
                user = userImageService.generatePresignedUrlForAvatar(user);
                // Update the messageInfo with refreshed URL and expiry
                messageInfo.setAvatarUrl(user.getAvatarUrl());
                messageInfo.setPresignedUrlExpiresAt(user.getPresignedUrlExpiresAt());
                return user.getAvatarUrl();
            }
        } catch (Exception e) {
            logger.errorf(e, "Failed to refresh avatar URL for user: userId=%d", messageInfo.getSenderUserId());
        }
        // Return original URL if refresh fails
        return messageInfo.getAvatarUrl();
    }

    /**
     * Update room metadata when a message is deleted.
     * If the deleted message is the room's last_message_id, recompute the latest non-deleted message.
     * This prevents race conditions by running inside a transaction.
     *
     * @param deletedMessage The message that was deleted
     * @param room The room to potentially update
     */
    private void updateRoomLastMessageOnDelete(MessageDto deletedMessage, Room room) {
        // Only recompute if the deleted message was the room's last message
        if (room.getLastMessageId() == null || !room.getLastMessageId().equals(deletedMessage.messageId())) {
            logger.infof("Deleted message %d is not the last message in room %d, no recomputation needed",
                    deletedMessage.messageId(), room.getRoomId());
            return;
        }

        logger.infof("Deleted message %d is the last message in room %d, recomputing last non-deleted message",
                deletedMessage.messageId(), room.getRoomId());

        // Find the latest non-deleted message
        LastNonDeletedMessage lastNonDeleted = messageRepository.findLastNonDeletedMessage(room.getRoomId());

        if (lastNonDeleted != null) {
            // Update room with the last non-deleted message
            room.setLastMessageId(lastNonDeleted.getMessageId());
            room.setLastMessageAt(lastNonDeleted.getCreatedAt());
//            room.setLastRoomSeq(lastNonDeleted.getRoomSeq());

            logger.infof("Recomputed room %d: lastMessageId=%d, lastRoomSeq=%d, lastMessageAt=%s",
                    room.getRoomId(), lastNonDeleted.getMessageId(), lastNonDeleted.getRoomSeq(),
                    lastNonDeleted.getCreatedAt());
        } else {
            // No non-deleted messages exist, reset to defaults
            room.setLastMessageId(null);
            room.setLastMessageAt(null);

            logger.infof("No non-deleted messages in room %d, reset last message metadata to defaults",
                    room.getRoomId());
        }
    }
}