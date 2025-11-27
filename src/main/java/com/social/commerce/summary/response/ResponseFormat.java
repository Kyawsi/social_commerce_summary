package com.social.commerce.summary.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.Optional;

public class ResponseFormat {
    @Getter
    @JsonProperty("success") private Boolean success;
    @JsonInclude(JsonInclude.Include.ALWAYS) @Getter @Setter
    @JsonProperty("data") private Optional<Object> data;
    @Getter @Setter @JsonProperty("message") private Optional<String> message;
    @Getter @Setter @JsonProperty("timestamp")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ")
    private Optional<ZonedDateTime> timestamp;

    @Builder(builderMethodName = "successResponse")
    public static ResponseFormat createSuccessResponse(Object object, String message) {
        ResponseFormat response = new ResponseFormat();
        response.setSuccess(true);
        response.setTimestamp(Optional.of(ZonedDateTime.now()));
        response.setMessage(Optional.ofNullable(message));
        response.setData(Optional.ofNullable(object));
        return response;
    }


    public void setSuccess(boolean isSuccess) {
        this.success = isSuccess;
        if (this.success) {
            timestamp = Optional.empty();
            message = Optional.empty();
        } else {
            timestamp = Optional.of(ZonedDateTime.now());
        }
    }

    @Builder(builderMethodName = "failedResponse", builderClassName = "FailedResponseBuilder")
    public static ResponseFormat newFailedResponse(@NonNull String message, String error, Object data, String uuid) {
        ResponseFormat response = new ResponseFormat();
        response.setSuccess(false);
        response.setTimestamp(Optional.of(ZonedDateTime.now()));
        response.setMessage(Optional.of(message));

        if (data != null) {
            response.setData(Optional.of(data));
        }
        return response;
    }
}
