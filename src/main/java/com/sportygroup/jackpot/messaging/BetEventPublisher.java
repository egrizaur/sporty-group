package com.sportygroup.jackpot.messaging;

import com.sportygroup.jackpot.dto.BetMessage;

/**
 * Publishes a bet to the {@code jackpot-bets} topic. Two implementations exist:
 * a real Kafka publisher and an in-memory mock (selected via configuration).
 */
public interface BetEventPublisher {

    void publish(BetMessage bet);
}
