package jp.co.scft.shienbe.canned.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jp.co.scft.shienbe.canned.dto.CannedCreateRequest;
import jp.co.scft.shienbe.canned.dto.CannedCreateResponse;
import jp.co.scft.shienbe.canned.dto.CannedDeleteResponse;
import jp.co.scft.shienbe.canned.dto.CannedMessageDto;
import jp.co.scft.shienbe.canned.dto.CannedReorderRequest;
import jp.co.scft.shienbe.canned.dto.CannedReorderResponse;
import jp.co.scft.shienbe.canned.dto.RecentCannedRequest;
import jp.co.scft.shienbe.canned.dto.RecentCannedResponse;
import jp.co.scft.shienbe.canned.model.MyTempCannedMessage;
import jp.co.scft.shienbe.canned.model.RecentCannedMessage;
import jp.co.scft.shienbe.canned.model.SystemCannedMessage;
import jp.co.scft.shienbe.canned.repository.MyTempCannedRepositoryInterface;
import jp.co.scft.shienbe.canned.repository.RecentCannedRepositoryInterface;
import jp.co.scft.shienbe.canned.repository.SystemCannedRepositoryInterface;
import jp.co.scft.shienbe.common.exception.ResourceNotFoundException;
import jp.co.scft.shienbe.common.validation.UserValidator;
import jp.co.scft.shienbe.user.User;
import jp.co.scft.shienbe.user.repository.UserRepositoryInterface;
import jp.co.scft.shienbe.common.exception.ValidationException;

import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

@ApplicationScoped
public class CannedService implements CannedServiceInterface {

    // Allowed group types as per ENUM definition
    private static final List<String> ALLOWED_GROUP_TYPES = List.of("my Temp", "あいさつ", "報告", "生活");
    private static final int MAX_RECENT_MESSAGES = 10;

    @Inject
    MyTempCannedRepositoryInterface myTempCannedRepository;

    @Inject
    SystemCannedRepositoryInterface systemCannedRepository;

    @Inject
    RecentCannedRepositoryInterface recentCannedRepository;

    @Inject
    UserRepositoryInterface userRepository;

    @Inject
    UserValidator userValidator;


    @Override
    @Transactional
    public CannedCreateResponse createCannedMessage(CannedCreateRequest cannedCreateRequest, Long userId) {
        // Validate user exists
        userValidator.validateUsersExistOrActive(List.of(userId));

        User user = userRepository.findById(userId).orElse(null);
        // Validate required parameters
        if (cannedCreateRequest.japaneseText() == null || cannedCreateRequest.japaneseText().trim().isEmpty()) {
            throw new ValidationException("Japanese text is required and cannot be empty");
        }

        // Native text is required only for non-Japanese users
        if (!"ja".equals(user.getNativeLanguage())) {
            if (cannedCreateRequest.nativeText() == null || cannedCreateRequest.nativeText().trim().isEmpty()) {
                throw new ValidationException("Native text is required and cannot be empty");
            }
        }

        // Default group type for user-created messages
        String groupType = "my Temp";

        // Check if user already has 10 canned messages
        int userMessageCount = myTempCannedRepository.countMessagesByUser(userId);
        if (userMessageCount >= MAX_RECENT_MESSAGES) {
            throw new ValidationException("You have reached the maximum limit of 10 canned messages");
        }

        // Get the maximum position for this user and group type
        Integer maxPosition = myTempCannedRepository.findMaxPositionByUserIdAndGroupType(userId, groupType);
        Integer newPosition = (maxPosition == null) ? 0 : maxPosition + 1;

        // Create the entity from the request
        MyTempCannedMessage message = cannedCreateRequest.toMyTempCannedMessageEntity();
        message.setUserId(userId);
        message.setGroupType(groupType);
        message.setPosition(newPosition);

        // Save to database
        Long cannedId = myTempCannedRepository.create(message);

        // Retrieve the saved message to get all fields including auto-generated ones
        MyTempCannedMessage savedMessage = myTempCannedRepository.findById(cannedId);

        // Return response
        return CannedCreateResponse.from(savedMessage);
    }

    @Override
    public List<CannedMessageDto> getAllCannedMessages(Long userId) {

        userValidator.validateUsersExistOrActive(List.of(userId));
        // Get user's native language
        User user = userRepository.findById(userId).orElse(null);

        String nativeLanguage = user.getNativeLanguage();
        boolean isJapanese = "ja".equals(nativeLanguage);
        
        // Get all system canned messages
        List<SystemCannedMessage> systemMessages = systemCannedRepository.findAll();
        
        // Convert system messages to DTOs based on user's language
        List<CannedMessageDto> systemCannedMessages = systemMessages.stream()
                .map(msg -> {
                    // For Japanese users, nativeText should be null
                    // For non-Japanese users, include their native language text
                    String nativeText = isJapanese ? null : getNativeTextForLanguage(msg, nativeLanguage);
                    return CannedMessageDto.fromSystem(msg, nativeText);
                })
                .collect(Collectors.toList());
        
        // Get user's temp canned messages
        List<MyTempCannedMessage> myTempMessages = myTempCannedRepository.findAllByUserId(userId);
        
        // Convert temp messages to DTOs
        List<CannedMessageDto> userCannedMessages = myTempMessages.stream()
                .map(msg -> {
                    // For Japanese users, set nativeText to null in the response
                    if (isJapanese) {
                        return new CannedMessageDto(
                                msg.getCannedId(),
                                msg.getUserId(),
                                msg.getJapaneseText(),
                                null, // nativeText is null for Japanese users
                                msg.getGroupType(),
                                msg.getCreatedAt(),
                                msg.getPosition(),
                                false
                        );
                    } else {
                        // For non-Japanese users, include nativeText
                        return CannedMessageDto.fromMyTemp(msg);
                    }
                })
                .collect(Collectors.toList());
        
        // Combine both lists - system messages first, then user messages
        List<CannedMessageDto> allMessages = new ArrayList<>();
        allMessages.addAll(systemCannedMessages);
        allMessages.addAll(userCannedMessages);
        
        return allMessages;
    }

    private String getNativeTextForLanguage(SystemCannedMessage message, String nativeLanguage) {
        return switch (nativeLanguage) {
            case "vi" -> message.getVietnameseText();
            case "id" -> message.getIndonesianText();
            case "tl" -> message.getTagalogText();
            default -> message.getVietnameseText(); // Default to Vietnamese
        };
    }

    @Override
    @Transactional
    public CannedDeleteResponse deleteCannedMessage(Long cannedId, Long userId) {
        // Only user's temp canned messages can be deleted
        // System canned messages are in a different table and cannot be deleted
        userValidator.validateUsersExistOrActive(List.of(userId));

        MyTempCannedMessage cannedMessage = myTempCannedRepository.findById(cannedId);
        
        if (cannedMessage == null) {
            throw new ValidationException("Canned message not found or cannot be deleted");
        }
        
        // Verify the message belongs to the current user
        if (!cannedMessage.getUserId().equals(userId)) {
            throw new ValidationException("You can only delete your own canned messages");
        }
        
        // Store the position and group type before deletion
        Integer deletedPosition = cannedMessage.getPosition();
        String groupType = cannedMessage.getGroupType();
        
        // Delete the canned message from my_temp_canned_message
        // The related records in recent_canned_message will be automatically deleted due to ON DELETE CASCADE
        int deletedRows = myTempCannedRepository.deleteById(cannedId);
        
        if (deletedRows == 0) {
            throw new ResourceNotFoundException("Canned message not found!");
        }
        
        // Decrement positions of all messages after the deleted one in the same group (only for this user)
        myTempCannedRepository.decrementPositionsAfter(userId, groupType, deletedPosition);
        
        return new CannedDeleteResponse(cannedId);
    }

    @Override
    @Transactional
    public CannedReorderResponse reorderCannedMessages(CannedReorderRequest cannedReorderRequest, Long userId) {
        userValidator.validateUsersExistOrActive(List.of(userId));

        List<Long> cannedIds = cannedReorderRequest.cannedIds();
        
        // Check for duplicate canned IDs
        long distinctCount = cannedIds.stream().distinct().count();
        if (distinctCount != cannedIds.size()) {
            throw new ValidationException("Duplicate canned IDs are not allowed");
        }
        
        // Get all user's "my Temp" canned messages
        String groupType = "my Temp";
        List<MyTempCannedMessage> myTempMessages = myTempCannedRepository.findAllByUserId(userId);
        
        // Check if the count matches
        if (myTempMessages.size() != cannedIds.size()) {
            throw new ValidationException(
                String.format("You must provide all canned messages for reordering. Expected %d messages, but received %d",
                    myTempMessages.size(), cannedIds.size())
            );
        }
        
        // Extract all user's canned IDs for validation
        List<Long> userCannedIds = myTempMessages.stream()
                .map(MyTempCannedMessage::getCannedId)
                .collect(Collectors.toList());
        
        // Validate that all provided IDs exist in user's messages
        for (Long cannedId : cannedIds) {
            if (!userCannedIds.contains(cannedId)) {
                throw new ValidationException("Canned message ID " + cannedId + " does not belong to you or does not exist");
            }
        }
        
        // Validate that all user's messages are included in the request
        for (Long userCannedId : userCannedIds) {
            if (!cannedIds.contains(userCannedId)) {
                throw new ValidationException("Missing canned message ID " + userCannedId + " in the reorder request");
            }
        }
        
        // Update positions based on the order in the list (position starts from 0)
        // The updatePosition method includes userId in the WHERE clause for additional security
        for (int i = 0; i < cannedIds.size(); i++) {
            Long cannedId = cannedIds.get(i);
            Integer newPosition = i; // Position starts from 0
            myTempCannedRepository.updatePosition(cannedId, newPosition, userId);
        }
        
        return new CannedReorderResponse(cannedIds.size());
    }

    @Override
    @Transactional
    public void addRecentCannedMessage(RecentCannedRequest recentCannedRequest, Long userId) {
        // Validate request
        userValidator.validateUsersExistOrActive(List.of(userId));

        if (recentCannedRequest.cannedId() == null) {
            throw new ValidationException("Canned ID is required");
        }
        
        if (recentCannedRequest.isSystem() == null) {
            throw new ValidationException("isSystem flag is required");
        }

        // Verify the canned message exists
        if (recentCannedRequest.isSystem()) {
            // Verify system canned message exists
            SystemCannedMessage systemMessage = systemCannedRepository.findById(recentCannedRequest.cannedId());
            if (systemMessage == null) {
                throw new ValidationException("System canned message not found");
            }
        } else {
            // Verify user's temp canned message exists and belongs to the user
            MyTempCannedMessage myTempMessage = myTempCannedRepository.findById(recentCannedRequest.cannedId());
            if (myTempMessage == null) {
                throw new ValidationException("Canned message not found");
            }
            if (!myTempMessage.getUserId().equals(userId)) {
                throw new ValidationException("You can only add your own canned messages to recent");
            }
        }

        // Check if this message already exists in user's recent messages
        RecentCannedMessage existingMessage = null;
        if (recentCannedRequest.isSystem()) {
            existingMessage = recentCannedRepository.findByUserIdAndSystemCannedId(userId, recentCannedRequest.cannedId());
        } else {
            existingMessage = recentCannedRepository.findByUserIdAndMyTempCannedId(userId, recentCannedRequest.cannedId());
        }

        // If message already exists, update the used_at timestamp only
        if (existingMessage != null) {
            recentCannedRepository.updateUsedAt(existingMessage.getId());
            return;
        }

        // Message doesn't exist, check if user already has 10 recent messages
        int recentCount = recentCannedRepository.countByUserId(userId);
        if (recentCount >= MAX_RECENT_MESSAGES) {
            // Delete the oldest one
            RecentCannedMessage oldest = recentCannedRepository.findOldestByUserId(userId);
            if (oldest != null) {
                recentCannedRepository.deleteById(oldest.getId());
            }
        }

        // Create new recent message
        RecentCannedMessage recentMessage = new RecentCannedMessage();
        recentMessage.setUserId(userId);
        recentMessage.setIsSystem(recentCannedRequest.isSystem());
        
        if (recentCannedRequest.isSystem()) {
            recentMessage.setSystemCannedId(recentCannedRequest.cannedId());
            recentMessage.setMyTempCannedId(null);
        } else {
            recentMessage.setSystemCannedId(null);
            recentMessage.setMyTempCannedId(recentCannedRequest.cannedId());
        }

        recentCannedRepository.create(recentMessage);
    }

    @Override
    public List<RecentCannedResponse> getRecentCannedMessages(Long userId) {
        // Verify user exists and get native language
        userValidator.validateUsersExistOrActive(List.of(userId));

        User user = userRepository.findById(userId).orElse(null);
        String nativeLanguage = user.getNativeLanguage();
        boolean isJapanese = "ja".equals(nativeLanguage);

        // Get all recent messages for the user (sorted by most recent first)
        List<RecentCannedMessage> recentMessages = recentCannedRepository.findAllByUserId(userId);

        // Build response list
        List<RecentCannedResponse> responses = new ArrayList<>();
        
        for (RecentCannedMessage recent : recentMessages) {
            String japaneseText = null;
            String nativeText = null;
            String groupType = null;
            Long cannedId = null;

            if (recent.getIsSystem()) {
                // System canned message
                cannedId = recent.getSystemCannedId();
                SystemCannedMessage systemMessage = systemCannedRepository.findById(cannedId);
                if (systemMessage != null) {
                    japaneseText = systemMessage.getJapaneseText();
                    groupType = systemMessage.getGroupType();
                    // For non-Japanese users, include native text
                    if (!isJapanese) {
                        nativeText = getNativeTextForLanguage(systemMessage, nativeLanguage);
                    }
                }
            } else {
                // User's temp canned message
                cannedId = recent.getMyTempCannedId();
                MyTempCannedMessage myTempMessage = myTempCannedRepository.findById(cannedId);
                if (myTempMessage != null) {
                    japaneseText = myTempMessage.getJapaneseText();
                    groupType = myTempMessage.getGroupType();
                    // For non-Japanese users, include native text
                    if (!isJapanese) {
                        nativeText = myTempMessage.getNativeText();
                    }
                }
            }

            // Only add if the message still exists (it might have been deleted)
            if (japaneseText != null) {
                RecentCannedResponse response = new RecentCannedResponse(
                        recent.getId(),
                        cannedId,
                        japaneseText,
                        nativeText, // null for Japanese users
                        groupType,
                        recent.getIsSystem(),
                        recent.getUsedAt()
                );
                responses.add(response);
            }
        }

        return responses;
    }
}