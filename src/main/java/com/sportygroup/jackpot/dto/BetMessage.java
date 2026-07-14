package com.sportygroup.jackpot.dto;

import java.math.BigDecimal;

/**
 * The bet payload that travels over the {@code jackpot-bets} topic.
 */
public record BetMessage(
        String betId,
        String userId,
        String jackpotId,
        BigDecimal betAmount) {
}
