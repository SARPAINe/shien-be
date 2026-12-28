package jp.co.scft.shienbe.common.exception;

/**
 * Exception thrown for authentication related errors.
 */
public class AuthenticationException extends BusinessException {
    
    public AuthenticationException(String message) {
        super(message);
    }
    
    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    @Override
    public int getStatusCode() {
        return 401;
    }
}