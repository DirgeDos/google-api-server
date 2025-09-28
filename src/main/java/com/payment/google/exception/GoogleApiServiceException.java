package com.payment.google.exception;

public class GoogleApiServiceException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private int code;

    public GoogleApiServiceException(int errorCode) {
        this.code = errorCode;
    }

    public GoogleApiServiceException(int errorCode, String errorMessage) {
        super(errorMessage);
        this.code = errorCode;
    }

    public int getErrorCode() {
        return this.code;
    }
}
