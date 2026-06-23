package org.example.models.error;

public final class TransactionSystemError {

    private TransactionSystemError() {
    }

    public static ServiceException raise(
            ErrorCode errorCode
    ) {

        return new ServiceException(
                errorCode,
                errorCode.getMessage()
        );
    }

    public static ServiceException raise(
            ErrorCode errorCode,
            String message
    ) {

        return new ServiceException(
                errorCode,
                message
        );
    }
}