package jp.co.scft.shienbe.user;

import java.util.List;

import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserDomainMapper {

        @Select("SELECT user_id, first_name, last_name, romanized_name, email, avatar_url, " +
                        "image_key, presigned_url_expires_at, native_language, session_id, status, created_at, updated_at FROM users ORDER BY romanized_name ASC")
        List<User> findAll();

        @Select("SELECT user_id, first_name, last_name, romanized_name, email, avatar_url, " +
                        "image_key, presigned_url_expires_at, native_language, session_id, status, created_at, updated_at FROM users WHERE user_id = #{userId}")
        User findById(Long userId);

        @Select("SELECT user_id, first_name, last_name, romanized_name, email, password_hash, avatar_url, " +
                        "image_key, presigned_url_expires_at, native_language, session_id, status, created_at, updated_at FROM users WHERE email = #{email}")
        User findByEmail(String email);

        @Insert("INSERT INTO users (first_name, last_name, romanized_name, email, password_hash, avatar_url, " +
                        "image_key, presigned_url_expires_at, native_language, session_id, status) VALUES (#{firstName}, #{lastName}, #{romanizedName}, #{email}, #{passwordHash}, " +
                        "#{avatarUrl}, #{imageKey}, #{presignedUrlExpiresAt}, #{nativeLanguage}, #{sessionId}, #{status})")
        @Options(useGeneratedKeys = true, keyProperty = "userId")
        void insert(User user);

        // TODO: update romanized_name when first_name or last_name changes
        @Update("UPDATE users SET first_name = #{firstName}, last_name = #{lastName}, " +
                        "romanized_name = #{romanizedName}, email = #{email}, avatar_url = #{avatarUrl}, " +
                        "image_key = #{imageKey}, presigned_url_expires_at = #{presignedUrlExpiresAt}, " +
                        "native_language = #{nativeLanguage}, status = #{status}, updated_at = (UTC_TIMESTAMP(6)) WHERE user_id = #{userId}")
        int update(User user);

        @Delete("DELETE FROM users WHERE user_id = #{userId}")
        int deleteById(Long userId);

        @Select("SELECT COUNT(*) FROM users WHERE email = #{email} AND user_id != #{userId}")
        int countByEmailExcludingId(@Param("email") String email, @Param("userId") Long userId);

        @Select("SELECT COUNT(*) FROM users WHERE email = #{email}")
        int countByEmail(String email);

        // Additional useful queries
        @Select("SELECT COUNT(*) FROM users WHERE status = 'active'")
        int countActiveUsers();

        @Select("SELECT user_id, first_name, last_name, romanized_name, email, password_hash, avatar_url, " +
                        "image_key, presigned_url_expires_at, native_language, session_id, status, created_at, updated_at FROM users WHERE status = #{status}")
        List<User> findByStatus(String status);

        @Select("SELECT user_id, first_name, last_name, romanized_name, email, password_hash, avatar_url, " +
                        "image_key, presigned_url_expires_at, native_language, session_id, status, created_at, updated_at FROM users WHERE native_language = #{language}")
        List<User> findByNativeLanguage(String language);

        @Select("""
            SELECT user_id, first_name, last_name, romanized_name, email, avatar_url, image_key, presigned_url_expires_at, native_language, session_id, status, created_at, updated_at
            FROM users
            WHERE status = 'active' AND user_id != #{userId}
            ORDER BY romanized_name ASC
        """)
        List<User> findAllActiveUsersExcludingId(@Param("userId") Long userId);

        // Session management
        @Update("UPDATE users SET session_id = #{sessionId}, updated_at = (UTC_TIMESTAMP(6)) WHERE user_id = #{userId}")
        int updateSessionId(@Param("userId") Long userId, @Param("sessionId") String sessionId);

        @Select("SELECT session_id FROM users WHERE user_id = #{userId}")
        String getSessionId(@Param("userId") Long userId);

        // XML-based mappers
        List<User> findNameByIds(@Param("userIds") List<Long> userIds);

        List<User> findUsersByIds(List<Long> userIds);

        List<User> findActiveUsersExcludingIds(List<Long> userIds);
}