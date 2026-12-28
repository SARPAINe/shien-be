package jp.co.scft.shienbe.common.exception;

/**
 * Exception thrown when access is forbidden due to user status or permissions.
 */
public class ForbiddenAccessException extends BusinessException {

    public ForbiddenAccessException(String message) {
        super(message);
    }

    @Override
    public int getStatusCode() {
        return 403;
    }
}
