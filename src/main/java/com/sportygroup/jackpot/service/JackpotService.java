package com.sportygroup.jackpot.service;

import com.sportygroup.jackpot.domain.Jackpot;
import com.sportygroup.jackpot.domain.JackpotContribution;
import com.sportygroup.jackpot.domain.JackpotReward;
import com.sportygroup.jackpot.dto.BetMessage;
import com.sportygroup.jackpot.dto.RewardResponse;
import com.sportygroup.jackpot.repository.JackpotContributionRepository;
import com.sportygroup.jackpot.repository.JackpotRepository;
import com.sportygroup.jackpot.repository.JackpotRewardRepository;
import com.sportygroup.jackpot.strategy.contribution.ContributionStrategyFactory;
import com.sportygroup.jackpot.strategy.reward.RewardChanceStrategyFactory;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JackpotService {

    private static final Logger log = LoggerFactory.getLogger(JackpotService.class);

    private final JackpotRepository jackpotRepository;
    private final JackpotContributionRepository contributionRepository;
    private final JackpotRewardRepository rewardRepository;
    private final ContributionStrategyFactory contributionStrategyFactory;
    private final RewardChanceStrategyFactory rewardStrategyFactory;
    private final RandomProvider randomProvider;

    public JackpotService(JackpotRepository jackpotRepository,
                          JackpotContributionRepository contributionRepository,
                          JackpotRewardRepository rewardRepository,
                          ContributionStrategyFactory contributionStrategyFactory,
                          RewardChanceStrategyFactory rewardStrategyFactory,
                          RandomProvider randomProvider) {
        this.jackpotRepository = jackpotRepository;
        this.contributionRepository = contributionRepository;
        this.rewardRepository = rewardRepository;
        this.contributionStrategyFactory = contributionStrategyFactory;
        this.rewardStrategyFactory = rewardStrategyFactory;
        this.randomProvider = randomProvider;
    }

    /**
     * Contributes a bet to its matching jackpot pool. Bets that reference an
     * unknown jackpot are ignored (logged and skipped), as the requirement only
     * asks us to contribute when a matching jackpot exists.
     */
    @Transactional
    public Optional<JackpotContribution> contribute(BetMessage bet) {
        Optional<Jackpot> maybeJackpot = jackpotRepository.findById(bet.jackpotId());
        if (maybeJackpot.isEmpty()) {
            log.warn("No matching jackpot '{}' for bet '{}' - skipping contribution",
                    bet.jackpotId(), bet.betId());
            return Optional.empty();
        }

        Jackpot jackpot = maybeJackpot.get();
        BigDecimal contributionAmount = contributionStrategyFactory
                .forType(jackpot.getContributionType())
                .contribution(jackpot, bet.betAmount());

        jackpot.addToPool(contributionAmount);
        jackpotRepository.save(jackpot);

        JackpotContribution contribution = new JackpotContribution(
                bet.betId(),
                bet.userId(),
                jackpot.getId(),
                bet.betAmount(),
                contributionAmount,
                jackpot.getCurrentPoolValue(),
                Instant.now());
        contribution = contributionRepository.save(contribution);

        log.info("Bet '{}' contributed {} to jackpot '{}' (pool now {})",
                bet.betId(), contributionAmount, jackpot.getId(), jackpot.getCurrentPoolValue());
        return Optional.of(contribution);
    }

    /**
     * Evaluates whether a previously contributing bet wins its jackpot. On a win
     * the whole current pool is awarded and the pool is reset to its initial
     * value.
     */
    @Transactional
    public RewardResponse evaluateReward(String betId) {
        JackpotContribution contribution = contributionRepository
                .findFirstByBetIdOrderByCreatedAtDesc(betId)
                .orElseThrow(() -> new BetNotFoundException(betId));

        Jackpot jackpot = jackpotRepository.findById(contribution.getJackpotId())
                .orElseThrow(() -> new JackpotNotFoundException(contribution.getJackpotId()));

        BigDecimal chance = rewardStrategyFactory.forType(jackpot.getRewardType()).winChance(jackpot);
        double roll = randomProvider.nextDouble();
        boolean won = roll < chance.doubleValue();

        log.info("Evaluating bet '{}' on jackpot '{}': chance={}, roll={}, won={}",
                betId, jackpot.getId(), chance, roll, won);

        if (!won) {
            return RewardResponse.notWon(betId, jackpot.getId());
        }

        BigDecimal rewardAmount = jackpot.getCurrentPoolValue();
        JackpotReward reward = new JackpotReward(
                betId,
                contribution.getUserId(),
                jackpot.getId(),
                rewardAmount,
                Instant.now());
        rewardRepository.save(reward);

        jackpot.resetPool();
        jackpotRepository.save(jackpot);

        log.info("Bet '{}' WON jackpot '{}' reward of {} - pool reset to {}",
                betId, jackpot.getId(), rewardAmount, jackpot.getCurrentPoolValue());
        return RewardResponse.won(betId, jackpot.getId(), rewardAmount);
    }
}
