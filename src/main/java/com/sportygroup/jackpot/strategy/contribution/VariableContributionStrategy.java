package com.sportygroup.jackpot.strategy.contribution;

import com.sportygroup.jackpot.domain.ContributionType;
import com.sportygroup.jackpot.domain.Jackpot;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

/**
 * Contributes a percentage of the bet amount that starts high and decreases
 * linearly (at a fixed rate) as the pool grows from its initial value towards
 * the configured pool limit.
 * <p>
 * effectiveRate = base - (base - floor) * progress, where
 * progress = clamp((current - initial) / (limit - initial), 0, 1).
 */
@Component
public class VariableContributionStrategy implements ContributionStrategy {

    private static final int RATE_SCALE = 10;

    @Override
    public ContributionType type() {
        return ContributionType.VARIABLE;
    }

    @Override
    public BigDecimal contribution(Jackpot jackpot, BigDecimal betAmount) {
        BigDecimal effectiveRate = effectiveRate(jackpot);
        return betAmount.multiply(effectiveRate).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal effectiveRate(Jackpot jackpot) {
        BigDecimal base = jackpot.getContributionRate();
        BigDecimal floor = jackpot.getContributionRateFloor();
        BigDecimal span = jackpot.getPoolLimit().subtract(jackpot.getInitialPoolValue());

        if (span.signum() <= 0) {
            return base;
        }

        BigDecimal grown = jackpot.getCurrentPoolValue().subtract(jackpot.getInitialPoolValue());
        BigDecimal progress = grown.divide(span, RATE_SCALE, RoundingMode.HALF_UP);
        progress = clamp(progress);

        BigDecimal reduction = base.subtract(floor).multiply(progress);
        BigDecimal rate = base.subtract(reduction);
        return rate.max(floor);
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
