package com.sportygroup.jackpot.strategy.contribution;

import com.sportygroup.jackpot.domain.ContributionType;
import com.sportygroup.jackpot.domain.Jackpot;
import java.math.BigDecimal;

/**
 * Computes how much a given bet contributes to a jackpot pool.
 * <p>
 * To add a new contribution configuration, add a value to
 * {@link ContributionType} and register a new implementation of this interface
 * as a Spring bean. It is picked up automatically by
 * {@link ContributionStrategyFactory}.
 */
public interface ContributionStrategy {

    ContributionType type();

    /**
     * @param jackpot   the jackpot receiving the contribution (with its live pool state)
     * @param betAmount the stake placed by the user
     * @return the amount to add to the jackpot pool
     */
    BigDecimal contribution(Jackpot jackpot, BigDecimal betAmount);
}
