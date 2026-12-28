package jp.co.scft.shienbe.s3.exception;

import jp.co.scft.shienbe.common.exception.BusinessException;

public class InvalidFileException extends BusinessException {

    public InvalidFileException(String message) {
        super(message);
    }

    public InvalidFileException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public int getStatusCode() {
        return 400; // Bad Request
    }
}

