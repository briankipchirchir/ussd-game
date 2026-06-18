package com.boxing.ussd.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UssdResponse {
    private String message;
    private boolean continueSession;

    public static UssdResponse con(String message) {
        return new UssdResponse(message, true);
    }

    public static UssdResponse end(String message) {
        return new UssdResponse(message, false);
    }
}
