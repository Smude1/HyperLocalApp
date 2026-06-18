package com.hyperlocal.app.common.network;

/**
 * Thrown by repositories when a network call fails — either due to a
 * non-2xx HTTP response (with a parsed ApiErrorBody) or an IOException
 * (no connectivity). ViewModels catch this and convert it into a
 * user-facing message instead of leaking Retrofit/OkHttp internals to the UI.
 */
public class ApiException extends RuntimeException {

    private final int httpStatusCode; // -1 if not an HTTP error (e.g. no connectivity)
    private final String errorCode;   // backend-defined code, e.g. "EMAIL_TAKEN"

    public ApiException(String message, int httpStatusCode, String errorCode) {
        super(message);
        this.httpStatusCode = httpStatusCode;
        this.errorCode = errorCode;
    }

    public ApiException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatusCode = -1;
        this.errorCode = null;
    }

    public int getHttpStatusCode() {
        return httpStatusCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public boolean isNetworkError() {
        return httpStatusCode == -1;
    }
}
