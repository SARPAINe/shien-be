package jp.co.scft.shienbe.common.validation;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.common.exception.ResourceNotFoundException;
import jp.co.scft.shienbe.common.exception.ValidationException;
import jp.co.scft.shienbe.common.exception.ForbiddenAccessException;
import jp.co.scft.shienbe.user.User;
import jp.co.scft.shienbe.user.UserDomainMapper;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import jp.co.scft.shienbe.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ApplicationScoped
public class UserValidator {
    @Inject
    UserRepository userRepository;

    @Inject
    UserDomainMapper userDomainMapper;

    private static final Logger logger = LoggerFactory.getLogger(UserValidator.class);

    // Helper: Check for missing user IDs
    private List<Long> getMissingUserIds(List<Long> userIds, List<User> users) {
        Set<Long> foundIds = users.stream()
                .map(User::getUserId)
                .collect(Collectors.toSet());
        return userIds.stream()
                .filter(id -> !foundIds.contains(id))
                .collect(Collectors.toList());
    }

    // Helper: Get inactive user names
    private List<String> getInactiveUserNames(List<User> users) {
        return users.stream()
                .filter(user -> "inactive".equalsIgnoreCase(user.getStatus()))
                .map(User::getFullName)
                .collect(Collectors.toList());
    }

    public void validateUsersExistOrActive(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            throw new ValidationException("User cannot be empty");
        }
        List<User> users = userRepository.findUsersByIds(userIds);

        List<Long> missingIds = getMissingUserIds(userIds, users);
        if (!missingIds.isEmpty()) {
            logger.warn("User(s) not found for IDs: {}", missingIds);
            if (userIds.size() == 1) {
                throw new ResourceNotFoundException("User not found");
            } else {
                throw new ResourceNotFoundException("Users not found");
            }
        }
        List<String> inactiveNames = getInactiveUserNames(users);
        if (!inactiveNames.isEmpty()) {
            String message = "Inactive user: " + String.join(", ", inactiveNames);
            throw new ForbiddenAccessException(message);
        }
    }

    public void validateUsersExist(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            throw new ValidationException("User cannot be empty");
        }
        List<User> users = userRepository.findUsersByIds(userIds);
            List<Long> missingIds = getMissingUserIds(userIds, users);
            if (!missingIds.isEmpty()) {
                logger.warn("User(s) not found for IDs: {}", missingIds);
                if (userIds.size() == 1) {
                    throw new ResourceNotFoundException("User not found");
                } else {
                    throw new ResourceNotFoundException("Users not found");
                }
            }
    }

    public void validateUsersAreActive(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            throw new ValidationException("User cannot be empty");
        }
        // Fetch only the users with the given IDs
        List<User> users = userRepository.findUsersByIds(userIds);
        List<String> inactiveNames = getInactiveUserNames(users);
        if (!inactiveNames.isEmpty()) {
            String message = "Inactive user: " + String.join(", ", inactiveNames);
            throw new ForbiddenAccessException(message);
        }
    }
}
