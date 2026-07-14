package com.sportygroup.jackpot.strategy;

import static org.assertj.core.api.Assertions.assertThat;

import com.sportygroup.jackpot.domain.ContributionType;
import com.sportygroup.jackpot.domain.Jackpot;
import com.sportygroup.jackpot.domain.RewardType;
import com.sportygroup.jackpot.strategy.reward.FixedRewardChanceStrategy;
import com.sportygroup.jackpot.strategy.reward.VariableRewardChanceStrategy;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class RewardChanceStrategyTest {

    private final FixedRewardChanceStrategy fixed = new FixedRewardChanceStrategy();
    private final VariableRewardChanceStrategy variable = new VariableRewardChanceStrategy();

    @Test
    void fixedChanceIsConstant() {
        assertThat(fixed.winChance(variableJackpot())).isEqualByComparingTo("0.01");
    }

    @Test
    void variableChanceGrowsWithPool() {
        Jackpot jackpot = variableJackpot(); // base 1%, limit 5000, current 1000
        BigDecimal atStart = variable.winChance(jackpot);

        jackpot.addToPool(new BigDecimal("1500")); // current 2500 -> halfway
        BigDecimal midway = variable.winChance(jackpot);

        assertThat(midway).isGreaterThan(atStart);
    }

    @Test
    void variableChanceIsHundredPercentAtLimit() {
        Jackpot jackpot = variableJackpot();
        jackpot.addToPool(new BigDecimal("4000")); // current 5000 == limit
        assertThat(variable.winChance(jackpot)).isEqualByComparingTo("1");
    }

    private Jackpot variableJackpot() {
        return new Jackpot("J_VAR",
                new BigDecimal("1000"), new BigDecimal("5000"),
                ContributionType.VARIABLE, new BigDecimal("0.10"), new BigDecimal("0.01"),
                RewardType.VARIABLE, new BigDecimal("0.01"));
    }
}
