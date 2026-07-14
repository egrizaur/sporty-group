package com.sportygroup.jackpot.strategy.reward;

import com.sportygroup.jackpot.domain.Jackpot;
import com.sportygroup.jackpot.domain.RewardType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

/**
 * A reward chance that starts small and grows as the pool grows. Once the pool
 * reaches (or exceeds) the configured limit, the chance becomes 100%.
 * <p>
 * chance = base + (1 - base) * progress, where
 * progress = clamp(current / limit, 0, 1).
 */
@Component
public class VariableRewardChanceStrategy implements RewardChanceStrategy {

    private static final int SCALE = 10;

    @Override
    public RewardType type() {
        return RewardType.VARIABLE;
    }

    @Override
    public BigDecimal winChance(Jackpot jackpot) {
        BigDecimal limit = jackpot.getPoolLimit();
        BigDecimal current = jackpot.getCurrentPoolValue();

        if (limit.signum() <= 0 || current.compareTo(limit) >= 0) {
            return BigDecimal.ONE;
        }

        BigDecimal base = jackpot.getRewardBaseChance();
        BigDecimal progress = current.divide(limit, SCALE, RoundingMode.HALF_UP);
        progress = clamp(progress);

        BigDecimal chance = base.add(BigDecimal.ONE.subtract(base).multiply(progress));
        return clamp(chance);
    }

    private BigDecimal clamp(BigDecimal value) {
        if (value.signum() < 0) {
            return BigDecimal.ZERO;
        }
        if (value.compareTo(BigDecimal.ONE) > 0) {
            return BigDecimal.ONE;
        }
        return value;
    }
}
