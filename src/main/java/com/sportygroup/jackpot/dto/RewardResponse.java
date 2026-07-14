package com.sportygroup.jackpot.dto;

import java.math.BigDecimal;

/**
 * Result of evaluating a bet for a jackpot reward.
 *
 * @param betId        the evaluated bet
 * @param jackpotId    the jackpot the bet contributed to
 * @param won          whether the bet won the jackpot
 * @param rewardAmount the amount won ({@code null} when the bet did not win)
 */
public record RewardResponse(
        String betId,
        String jackpotId,
        boolean won,
        BigDecimal rewardAmount) {

    public static RewardResponse notWon(String betId, String jackpotId) {
        return new RewardResponse(betId, jackpotId, false, null);
    }

    public static RewardResponse won(String betId, String jackpotId, BigDecimal rewardAmount) {
        return new RewardResponse(betId, jackpotId, true, rewardAmount);
    }
}
