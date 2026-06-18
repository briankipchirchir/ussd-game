package com.boxing.ussd.controller;

import com.boxing.ussd.model.Bet;
import com.boxing.ussd.model.BetStatus;
import com.boxing.ussd.repository.BetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/mpesa")
@RequiredArgsConstructor
@Slf4j
public class MpesaCallbackController {

    private final BetRepository betRepository;

    @PostMapping("/callback")
    public ResponseEntity<?> callback(@RequestBody Map<String, Object> payload) {
        log.info("M-Pesa callback received: {}", payload);

        try {
            Map<String, Object> body = (Map<String, Object>)
                payload.get("Body");
            Map<String, Object> stkCallback = (Map<String, Object>)
                body.get("stkCallback");

            int resultCode = (int) stkCallback.get("ResultCode");
            String checkoutId = stkCallback.get("CheckoutRequestID").toString();

            if (resultCode == 0) {
                // Payment successful
                Map<String, Object> metadata = (Map<String, Object>)
                    stkCallback.get("CallbackMetadata");
                List<Map<String, Object>> items = (List<Map<String, Object>>)
                    metadata.get("Item");

                double amount = 0;
                String mpesaRef = "";
                String phone = "";

                for (Map<String, Object> item : items) {
                    String name = item.get("Name").toString();
                    switch (name) {
                        case "Amount"              -> amount    = Double.parseDouble(item.get("Value").toString());
                        case "MpesaReceiptNumber"  -> mpesaRef = item.get("Value").toString();
                        case "PhoneNumber"         -> phone     = item.get("Value").toString();
                    }
                }

                log.info("Payment confirmed: phone={} amount={} ref={}", phone, amount, mpesaRef);

                // Mark most recent PENDING bet for this phone as confirmed
                String finalPhone = "+" + phone;
                List<Bet> pending = betRepository
                    .findByPhoneNumberOrderByPlacedAtDesc(finalPhone)
                    .stream()
                    .filter(b -> b.getStatus() == BetStatus.PENDING)
                    .limit(1)
                    .toList();

                if (!pending.isEmpty()) {
                    Bet bet = pending.get(0);
                    bet.setStatus(BetStatus.PENDING); // stays PENDING until round resolves
                    betRepository.save(bet);
                    log.info("Bet ID {} payment confirmed via M-Pesa", bet.getId());
                }

            } else {
                log.warn("Payment failed or cancelled. ResultCode={}", resultCode);
            }

        } catch (Exception e) {
            log.error("Callback processing error: {}", e.getMessage());
        }

        return ResponseEntity.ok(Map.of("ResultCode", 0, "ResultDesc", "Accepted"));
    }
}
