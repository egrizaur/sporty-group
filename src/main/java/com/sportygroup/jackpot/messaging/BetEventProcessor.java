package com.sportygroup.jackpot.messaging;

import com.sportygroup.jackpot.dto.BetMessage;
import com.sportygroup.jackpot.service.JackpotService;
import org.springframework.stereotype.Component;

/**
 * Single entry point for processing a consumed bet. Both the real Kafka consumer
 * and the in-memory mock publisher route bets through here so the contribution
 * logic stays identical regardless of transport.
 */
@Component
public class BetEventProcessor {

    private final JackpotService jackpotService;

    public BetEventProcessor(JackpotService jackpotService) {
        this.jackpotService = jackpotService;
    }

    public void process(BetMessage bet) {
        jackpotService.contribute(bet);
    }
}
