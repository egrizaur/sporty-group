package com.sportygroup.jackpot.strategy.reward;

import com.sportygroup.jackpot.domain.RewardType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Resolves the {@link RewardChanceStrategy} for a given {@link RewardType}.
 * All strategy beans are auto-wired, so new strategies become available without
 * touching this class.
 */
@Component
public class RewardChanceStrategyFactory {

    private final Map<RewardType, RewardChanceStrategy> strategies =
            new EnumMap<>(RewardType.class);

    public RewardChanceStrategyFactory(List<RewardChanceStrategy> beans) {
        for (RewardChanceStrategy strategy : beans) {
            strategies.put(strategy.type(), strategy);
        }
    }

    public RewardChanceStrategy forType(RewardType type) {
        RewardChanceStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalStateException("No reward strategy registered for type " + type);
        }
        return strategy;
    }
}
