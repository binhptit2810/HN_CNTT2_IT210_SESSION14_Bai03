package com.attraction.session14_bai03.flashsale.dto;

import java.time.LocalDateTime;

public class ApiErrorResponse {

    private final LocalDateTime timestamp = LocalDateTime.now();
    private final String message;

    public ApiErrorResponse(String message) {
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getMessage() {
        return message;
    }
}

