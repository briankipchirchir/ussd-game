package com.boxing.ussd.dto;

import lombok.Data;

@Data
public class UssdRequest {
    private String sessionId;
    private String phoneNumber;
    private String networkCode;
    private String serviceCode;
    private String text;
}
