package jp.co.scft.shienbe.auth.service;

import jp.co.scft.shienbe.user.dto.LoginRequestDto;
import jp.co.scft.shienbe.user.dto.LoginResponseDto;

/**
 * Service interface for authentication operations.
 */
public interface AuthServiceInterface {

    /**
     * Authenticate user and generate tokens
     * 
     * @param loginRequest the login credentials
     * @return login response with user info and tokens
     */
    LoginResponseDto login(LoginRequestDto loginRequest);

    /**
     * Logout user by revoking the refresh token
     * 
     * @param refreshToken the refresh token to revoke
     */
    void logout(String refreshToken);

    /**
     * Logout user from all devices by revoking all tokens
     * 
     * @param userId the user ID
     */
    void logoutFromAllDevices(Long userId);

    /**
     * Refresh access token using refresh token
     * 
     * @param refreshToken the refresh token
     * @return new login response with updated tokens
     */
    LoginResponseDto refreshToken(String refreshToken);

    /**
     * Validate if a refresh token is valid
     * 
     * @param refreshToken the refresh token to validate
     * @return true if valid
     */
    boolean isValidRefreshToken(String refreshToken);
}