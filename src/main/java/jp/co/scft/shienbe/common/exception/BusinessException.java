package jp.co.scft.shienbe.common.exception;

/**
 * Base exception for business logic exceptions
 */
public abstract class BusinessException extends RuntimeException {
    
    public BusinessException(String message) {
        super(message);
    }
    
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Get the HTTP status code for this exception
     */
    public abstract int getStatusCode();
}