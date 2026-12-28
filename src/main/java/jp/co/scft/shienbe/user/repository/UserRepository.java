package jp.co.scft.shienbe.user.repository;

import jp.co.scft.shienbe.user.User;
import jp.co.scft.shienbe.user.UserDomainMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of UserRepository using MyBatis mapper.
 * Handles data access operations and converts between repository and mapper
 * contracts.
 */
@ApplicationScoped
public class UserRepository implements UserRepositoryInterface {

    @Inject
    UserDomainMapper userMapper;

    @Override
    public List<User> findAll() {
        return userMapper.findAll();
    }

    @Override
    public Optional<User> findById(Long userId) {
        User user = userMapper.findById(userId);
        return Optional.ofNullable(user);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        User user = userMapper.findByEmail(email);
        return Optional.ofNullable(user);
    }

    @Override
    public User save(User user) {
        userMapper.insert(user);
        // Fetch the created user to get the generated ID and timestamps
        return userMapper.findById(user.getUserId());
    }

    @Override
    public User update(User user) {
        int updatedRows = userMapper.update(user);
        if (updatedRows == 0) {
            throw new RuntimeException("User not found for update: " + user.getUserId());
        }
        // Fetch the updated user to get the latest timestamps
        return userMapper.findById(user.getUserId());
    }

    @Override
    public boolean deleteById(Long userId) {
        int deletedRows = userMapper.deleteById(userId);
        return deletedRows > 0;
    }

    @Override
    public boolean existsByEmailExcludingId(String email, Long excludeUserId) {
        return userMapper.countByEmailExcludingId(email, excludeUserId) > 0;
    }

    @Override
    public boolean existsByEmail(String email) {
        return userMapper.countByEmail(email) > 0;
    }

    @Override
    public List<User> findNameByIds(List<Long> userIds) {
        return userMapper.findNameByIds(userIds);
    }

    @Override
    public List<User> findUsersByIds(List<Long> userIds) {
        return userMapper.findUsersByIds(userIds);
    }

    @Override
    public List<User> findActiveUsersExcludingIds(List<Long> userIds) {
        return userMapper.findActiveUsersExcludingIds(userIds);
    }

    @Override
    public List<User> getCreateRoomCandidateUsers(Long userId) {
        List<User> result =  userMapper.findAllActiveUsersExcludingId(userId);
        System.out.println("result: " + result);

        return result;
    }

    @Override
    public boolean updateSessionId(Long userId, String sessionId) {
        int updatedRows = userMapper.updateSessionId(userId, sessionId);
        return updatedRows > 0;
    }

    @Override
    public String getSessionId(Long userId) {
        return userMapper.getSessionId(userId);
    }
}