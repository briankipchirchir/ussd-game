package com.boxing.ussd.controller;

import com.boxing.ussd.config.RateLimiterConfig;
import com.boxing.ussd.dto.UssdRequest;
import com.boxing.ussd.dto.UssdResponse;
import com.boxing.ussd.model.Bet;
import com.boxing.ussd.service.BetService;
import com.boxing.ussd.service.GameRoundService;
import com.boxing.ussd.service.MpesaService;
import com.boxing.ussd.service.PlayerService;
import com.boxing.ussd.service.UssdSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/ussd")
@RequiredArgsConstructor
@Slf4j
public class UssdController {

    private final PlayerService playerService;
    private final UssdSessionService sessionService;
    private final BetService betService;
    private final GameRoundService gameRoundService;
    private final MpesaService mpesaService;
    private final RateLimiterConfig rateLimiter;

    private static final int[] BOX_ODDS   = {0, 43, 38, 52, 29, 61, 44};
    private static final int[] BOX_AMOUNT = {0, 50, 100, 50, 200, 100, 150};

    @PostMapping(consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String handleUssd(UssdRequest request) {
        String sessionId   = request.getSessionId();
        String phoneNumber = request.getPhoneNumber();
        String text = request.getText() == null ? "" : request.getText().trim();

        log.info("USSD | session={} phone={} text={}", sessionId, phoneNumber, text);

        // Rate limit check
        if (!rateLimiter.isAllowed(phoneNumber)) {
            log.warn("Rate limit exceeded for phone={}", phoneNumber);
            return "END Umefika kikomo cha maombi. Jaribu tena baadaye.";
        }

        if (!playerService.isRegistered(phoneNumber)) {
            playerService.register(phoneNumber, phoneNumber);
        }

        UssdResponse response = route(sessionId, phoneNumber, text);
        String prefix = response.isContinueSession() ? "CON " : "END ";
        return prefix + response.getMessage();
    }

    private UssdResponse route(String sessionId, String phone, String text) {
        String[] inputs = text.split("\\*");
        String lastInput = inputs[inputs.length - 1];

        if (text.isEmpty()) {
            return boxMenu(sessionId, phone);
        }

        var session = sessionService.getSession(sessionId);
        String currentMenu = session.map(s -> s.getCurrentMenu()).orElse("BOX_MENU");

        return switch (currentMenu) {
            case "BOX_MENU"    -> handleBoxMenu(sessionId, phone, lastInput);
            case "BET_HISTORY" -> handleBetHistory(sessionId, phone, lastInput);
            default            -> boxMenu(sessionId, phone);
        };
    }

    private UssdResponse boxMenu(String sessionId, String phone) {
        sessionService.saveSession(sessionId, phone, "BOX_MENU", "");
        return UssdResponse.con(
            gameRoundService.getWinnerAnnouncement() + "\n" +
            "Jaribu bahati yako pia\n" +
            "1. Box 1\n" +
            "2. Box 2\n" +
            "3. Box 3\n" +
            "4. Box 4\n" +
            "5. Box 5\n" +
            "6. Box 6\n" +
            "7. Bet History"
        );
    }

    private UssdResponse handleBoxMenu(String sessionId, String phone, String input) {
        if ("7".equals(input)) {
            sessionService.saveSession(sessionId, phone, "BET_HISTORY", "");
            return showBetHistory(phone);
        }

        int boxNumber;
        try {
            boxNumber = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return boxMenu(sessionId, phone);
        }

        if (boxNumber < 1 || boxNumber > 6) {
            return boxMenu(sessionId, phone);
        }

        int odds   = BOX_ODDS[boxNumber];
        int amount = BOX_AMOUNT[boxNumber];

        betService.placeBet(phone, boxNumber, amount, odds);
        mpesaService.stkPush(phone, amount, "BOX" + boxNumber);

        sessionService.endSession(sessionId);
        return UssdResponse.end(
            "Ulichagua Box " + boxNumber + " @" + odds + ".\n" +
            "Bei: Ksh. " + amount + "\n" +
            "Tafadhali weka pin yako ya M-Pesa ili\n" +
            "kukamilisha muamala. Asante endelea kucheza"
        );
    }

    private UssdResponse showBetHistory(String phone) {
        List<Bet> bets = betService.getRecentBets(phone);
        if (bets.isEmpty()) {
            return UssdResponse.con(
                "=== Historia ya Bets ===\n" +
                "Bado hujaweka bet yoyote.\n\n" +
                "0. Rudi"
            );
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM HH:mm");
        StringBuilder sb = new StringBuilder("=== Historia ya Bets ===\n");
        for (Bet bet : bets) {
            sb.append("Box ").append(bet.getBoxNumber())
              .append(" Ksh.").append(bet.getAmount())
              .append(" - ").append(bet.getStatus())
              .append(" ").append(bet.getPlacedAt().format(fmt))
              .append("\n");
        }
        sb.append("\n0. Rudi");
        return UssdResponse.con(sb.toString());
    }

    private UssdResponse handleBetHistory(String sessionId, String phone, String input) {
        if ("0".equals(input)) {
            return boxMenu(sessionId, phone);
        }
        return showBetHistory(phone);
    }
}
