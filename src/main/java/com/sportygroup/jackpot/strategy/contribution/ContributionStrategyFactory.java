package com.sportygroup.jackpot.strategy.contribution;

import com.sportygroup.jackpot.domain.ContributionType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Resolves the {@link ContributionStrategy} for a given {@link ContributionType}.
 * All strategy beans are auto-wired, so new strategies become available without
 * touching this class.
 */
@Component
public class ContributionStrategyFactory {

    private final Map<ContributionType, ContributionStrategy> strategies =
            new EnumMap<>(ContributionType.class);

    public ContributionStrategyFactory(List<ContributionStrategy> beans) {
        for (ContributionStrategy strategy : beans) {
            strategies.put(strategy.type(), strategy);
        }
    }

    public ContributionStrategy forType(ContributionType type) {
        ContributionStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalStateException("No contribution strategy registered for type " + type);
        }
        return strategy;
    }
}
