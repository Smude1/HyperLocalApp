package com.hyperlocal.app.common.network;

import com.google.gson.annotations.SerializedName;

/**
 * Standard error envelope assumed for non-2xx responses, e.g.:
 * { "errorCode": "EMAIL_TAKEN", "message": "An account with this email already exists" }
 *
 * Adjust field names once the real backend contract is finalized — this is
 * the single place ApiException parsing depends on.
 */
public class ApiErrorBody {

    @SerializedName("errorCode")
    private String errorCode;

    @SerializedName("message")
    private String message;

    public String getErrorCode() {
        return errorCode;
    }

    public String getMessage() {
        return message;
    }
}
