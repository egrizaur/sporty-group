package com.sportygroup.jackpot.strategy.reward;

import com.sportygroup.jackpot.domain.Jackpot;
import com.sportygroup.jackpot.domain.RewardType;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

/**
 * A constant reward chance, independent of the pool size.
 */
@Component
public class FixedRewardChanceStrategy implements RewardChanceStrategy {

    @Override
    public RewardType type() {
        return RewardType.FIXED;
    }

    @Override
    public BigDecimal winChance(Jackpot jackpot) {
        return jackpot.getRewardBaseChance();
    }
}
