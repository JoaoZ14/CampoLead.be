package com.campolead.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorBody {
    String message;
    String error;
    List<FieldError> errors;

    @Value
    @Builder
    public static class FieldError {
        String message;
    }
}
