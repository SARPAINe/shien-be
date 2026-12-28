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
public interface UserTokenMapper {

    @Select("SELECT token_id, user_id, refresh_token, issued_at, expires_at, is_revoked " +
            "FROM user_tokens WHERE refresh_token = #{refreshToken} AND is_revoked = FALSE")
    UserToken findByRefreshToken(String refreshToken);

    @Select("SELECT token_id, user_id, refresh_token, issued_at, expires_at, is_revoked " +
            "FROM user_tokens WHERE user_id = #{userId} AND is_revoked = FALSE " +
            "ORDER BY issued_at DESC")
    List<UserToken> findActiveTokensByUserId(Long userId);

    @Select("SELECT token_id, user_id, refresh_token, issued_at, expires_at, is_revoked " +
            "FROM user_tokens WHERE user_id = #{userId} ORDER BY issued_at DESC")
    List<UserToken> findAllTokensByUserId(Long userId);

    @Insert("INSERT INTO user_tokens (user_id, refresh_token, issued_at, expires_at, is_revoked) " +
            "VALUES (#{userId}, #{refreshToken}, #{issuedAt}, #{expiresAt}, #{isRevoked})")
    @Options(useGeneratedKeys = true, keyProperty = "tokenId")
    void insert(UserToken userToken);

    @Update("UPDATE user_tokens SET is_revoked = TRUE WHERE refresh_token = #{refreshToken}")
    int revokeByRefreshToken(String refreshToken);

    @Update("UPDATE user_tokens SET is_revoked = TRUE WHERE user_id = #{userId}")
    int revokeAllTokensByUserId(Long userId);

    @Update("UPDATE user_tokens SET is_revoked = TRUE WHERE user_id = #{userId} AND token_id != #{excludeTokenId}")
    int revokeAllTokensByUserIdExcept(@Param("userId") Long userId, @Param("excludeTokenId") Long excludeTokenId);

    @Delete("DELETE FROM user_tokens WHERE expires_at < NOW()")
    int deleteExpiredTokens();

    @Delete("DELETE FROM user_tokens WHERE user_id = #{userId}")
    int deleteAllTokensByUserId(Long userId);

    @Delete("DELETE FROM user_tokens WHERE refresh_token = #{refreshToken}")
    int deleteByRefreshToken(String refreshToken);

    @Select("SELECT COUNT(*) FROM user_tokens WHERE user_id = #{userId} AND is_revoked = FALSE")
    int countActiveTokensByUserId(Long userId);
}