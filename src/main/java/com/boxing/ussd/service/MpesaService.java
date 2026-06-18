package com.boxing.ussd.service;

import com.boxing.ussd.config.MpesaConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MpesaService {

    private final MpesaConfig mpesaConfig;
    private final RestTemplate restTemplate;

    public String getAccessToken() {
        String credentials = mpesaConfig.getConsumerKey() + ":" + mpesaConfig.getConsumerSecret();
        String encoded = Base64.getEncoder().encodeToString(credentials.getBytes());

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Basic " + encoded);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(
            mpesaConfig.getAuthUrl(),
            HttpMethod.GET,
            entity,
            Map.class
        );

        Map body = response.getBody();
        if (body != null && body.containsKey("access_token")) {
            return body.get("access_token").toString();
        }
        throw new RuntimeException("Failed to get M-Pesa access token");
    }

    @Async
    public void stkPush(String phoneNumber, int amount, String accountRef) {
        try {
            String token     = getAccessToken();
            String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            String password  = Base64.getEncoder().encodeToString(
                (mpesaConfig.getShortcode() + mpesaConfig.getPasskey() + timestamp).getBytes()
            );

            String phone = formatPhone(phoneNumber);

            Map<String, Object> body = new HashMap<>();
            body.put("BusinessShortCode", mpesaConfig.getShortcode());
            body.put("Password", password);
            body.put("Timestamp", timestamp);
            body.put("TransactionType", "CustomerPayBillOnline");
            body.put("Amount", amount);
            body.put("PartyA", phone);
            body.put("PartyB", mpesaConfig.getShortcode());
            body.put("PhoneNumber", phone);
            body.put("CallBackURL", mpesaConfig.getCallbackUrl());
            body.put("AccountReference", accountRef);
            body.put("TransactionDesc", "Boxing Bet - " + accountRef);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(token);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                mpesaConfig.getStkUrl(),
                HttpMethod.POST,
                request,
                Map.class
            );
            log.info("STK Push response: {}", response.getBody());

        } catch (Exception e) {
            log.error("STK Push failed for {}: {}", phoneNumber, e.getMessage());
        }
    }

    private String formatPhone(String phone) {
        phone = phone.trim().replaceAll("\\s+", "");
        if (phone.startsWith("+")) phone = phone.substring(1);
        if (phone.startsWith("0"))  phone = "254" + phone.substring(1);
        if (!phone.startsWith("254")) phone = "254" + phone;
        return phone;
    }
}
