package jp.co.scft.shienbe.common.exception;

/**
 * Exception thrown when a resource is not found.
 */
public class ResourceNotFoundException extends BusinessException {
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    @Override
    public int getStatusCode() {
        return 404;
    }
}