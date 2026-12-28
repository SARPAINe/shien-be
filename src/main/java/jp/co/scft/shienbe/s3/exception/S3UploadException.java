package jp.co.scft.shienbe.s3.exception;

import jp.co.scft.shienbe.common.exception.BusinessException;

public class S3UploadException extends BusinessException {

    public S3UploadException(String message) {
        super(message);
    }

    public S3UploadException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public int getStatusCode() {
        return 500; // Internal Server Error
    }
}

