package jp.co.scft.shienbe.common.exception;

/**
 * Exception thrown when a resource already exists (conflict).
 */
public class ResourceAlreadyExistsException extends BusinessException {
    
    public ResourceAlreadyExistsException(String message) {
        super(message);
    }
    
    public ResourceAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
    
    @Override
    public int getStatusCode() {
        return 409;
    }
}