package com.sportygroup.jackpot.strategy.reward;

import com.sportygroup.jackpot.domain.Jackpot;
import com.sportygroup.jackpot.domain.RewardType;
import java.math.BigDecimal;

/**
 * Computes the probability (0..1) that a bet wins a jackpot.
 * <p>
 * To add a new reward configuration, add a value to {@link RewardType} and
 * register a new implementation of this interface as a Spring bean. It is picked
 * up automatically by {@link RewardChanceStrategyFactory}.
 */
public interface RewardChanceStrategy {

    RewardType type();

    /**
     * @param jackpot the jackpot being evaluated (with its live pool state)
     * @return the win probability as a fraction in the range [0, 1]
     */
    BigDecimal winChance(Jackpot jackpot);
}
