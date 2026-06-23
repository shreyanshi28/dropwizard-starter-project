package org.example.models.error;

import lombok.Getter;

@Getter
public class ServiceException
        extends RuntimeException {

    private final ErrorCode errorCode;

    private final String userMessage;

    public ServiceException(
            ErrorCode errorCode,
            String userMessage
    ) {
        super(userMessage);

        this.errorCode = errorCode;
        this.userMessage = userMessage;
    }
}
