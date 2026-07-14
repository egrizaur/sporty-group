package com.sportygroup.jackpot.strategy;

import static org.assertj.core.api.Assertions.assertThat;

import com.sportygroup.jackpot.domain.ContributionType;
import com.sportygroup.jackpot.domain.Jackpot;
import com.sportygroup.jackpot.domain.RewardType;
import com.sportygroup.jackpot.strategy.contribution.FixedContributionStrategy;
import com.sportygroup.jackpot.strategy.contribution.VariableContributionStrategy;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ContributionStrategyTest {

    private final FixedContributionStrategy fixed = new FixedContributionStrategy();
    private final VariableContributionStrategy variable = new VariableContributionStrategy();

    @Test
    void fixedContributionIsPercentageOfStake() {
        Jackpot jackpot = fixedJackpot();
        assertThat(fixed.contribution(jackpot, new BigDecimal("200")))
                .isEqualByComparingTo("10.00"); // 5% of 200
    }

    @Test
    void variableContributionStartsAtBaseRateWhenPoolIsAtInitial() {
        Jackpot jackpot = variableJackpot(); // base 10%, floor 1%, pool at initial
        assertThat(variable.contribution(jackpot, new BigDecimal("100")))
                .isEqualByComparingTo("10.00"); // 10% of 100
    }

    @Test
    void variableContributionReachesFloorAtPoolLimit() {
        Jackpot jackpot = variableJackpot();
        // grow pool from 1000 to the 5000 limit -> progress 1 -> rate == floor (1%)
        jackpot.addToPool(new BigDecimal("4000"));
        assertThat(variable.contribution(jackpot, new BigDecimal("100")))
                .isEqualByComparingTo("1.00"); // 1% of 100
    }

    private Jackpot fixedJackpot() {
        return new Jackpot("J_FIXED",
                new BigDecimal("1000"), new BigDecimal("10000"),
                ContributionType.FIXED, new BigDecimal("0.05"), new BigDecimal("0.05"),
                RewardType.FIXED, new BigDecimal("0.10"));
    }

    private Jackpot variableJackpot() {
        return new Jackpot("J_VAR",
                new BigDecimal("1000"), new BigDecimal("5000"),
                ContributionType.VARIABLE, new BigDecimal("0.10"), new BigDecimal("0.01"),
                RewardType.VARIABLE, new BigDecimal("0.01"));
    }
}
