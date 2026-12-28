package jp.co.scft.shienbe.common.exception;

/**
 * Exception thrown for validation errors.
 */
public class ValidationException extends BusinessException {

    public ValidationException(String message) {
        super(message);
    }

    @Override
    public int getStatusCode() {
        return 400;
    }
}