package com.sportygroup.jackpot.strategy.contribution;

import com.sportygroup.jackpot.domain.ContributionType;
import com.sportygroup.jackpot.domain.Jackpot;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

/**
 * Contributes a fixed percentage of the bet amount, independent of pool size.
 */
@Component
public class FixedContributionStrategy implements ContributionStrategy {

    @Override
    public ContributionType type() {
        return ContributionType.FIXED;
    }

    @Override
    public BigDecimal contribution(Jackpot jackpot, BigDecimal betAmount) {
        return betAmount.multiply(jackpot.getContributionRate())
                .setScale(2, RoundingMode.HALF_UP);
    }
}
