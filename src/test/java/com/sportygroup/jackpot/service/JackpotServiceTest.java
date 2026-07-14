package com.sportygroup.jackpot.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sportygroup.jackpot.domain.ContributionType;
import com.sportygroup.jackpot.domain.Jackpot;
import com.sportygroup.jackpot.domain.JackpotContribution;
import com.sportygroup.jackpot.domain.JackpotReward;
import com.sportygroup.jackpot.domain.RewardType;
import com.sportygroup.jackpot.dto.BetMessage;
import com.sportygroup.jackpot.dto.RewardResponse;
import com.sportygroup.jackpot.repository.JackpotContributionRepository;
import com.sportygroup.jackpot.repository.JackpotRepository;
import com.sportygroup.jackpot.repository.JackpotRewardRepository;
import com.sportygroup.jackpot.strategy.contribution.ContributionStrategyFactory;
import com.sportygroup.jackpot.strategy.contribution.FixedContributionStrategy;
import com.sportygroup.jackpot.strategy.contribution.VariableContributionStrategy;
import com.sportygroup.jackpot.strategy.reward.FixedRewardChanceStrategy;
import com.sportygroup.jackpot.strategy.reward.RewardChanceStrategyFactory;
import com.sportygroup.jackpot.strategy.reward.VariableRewardChanceStrategy;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JackpotServiceTest {

    @Mock
    private JackpotRepository jackpotRepository;
    @Mock
    private JackpotContributionRepository contributionRepository;
    @Mock
    private JackpotRewardRepository rewardRepository;
    @Mock
    private RandomProvider randomProvider;

    private JackpotService service;

    @BeforeEach
    void setUp() {
        ContributionStrategyFactory contributionFactory = new ContributionStrategyFactory(
                List.of(new FixedContributionStrategy(), new VariableContributionStrategy()));
        RewardChanceStrategyFactory rewardFactory = new RewardChanceStrategyFactory(
                List.of(new FixedRewardChanceStrategy(), new VariableRewardChanceStrategy()));
        service = new JackpotService(jackpotRepository, contributionRepository, rewardRepository,
                contributionFactory, rewardFactory, randomProvider);
    }

    @Test
    void contributeAddsToPoolAndPersistsContribution() {
        Jackpot jackpot = fixedJackpot();
        when(jackpotRepository.findById("J_FIXED")).thenReturn(Optional.of(jackpot));
        when(contributionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        BetMessage bet = new BetMessage("bet-1", "user-1", "J_FIXED", new BigDecimal("100"));
        Optional<JackpotContribution> result = service.contribute(bet);

        assertThat(result).isPresent();
        assertThat(result.get().getContributionAmount()).isEqualByComparingTo("5.00");
        assertThat(jackpot.getCurrentPoolValue()).isEqualByComparingTo("1005.00");
        verify(jackpotRepository).save(jackpot);
    }

    @Test
    void contributeIgnoresBetForUnknownJackpot() {
        when(jackpotRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

        Optional<JackpotContribution> result = service.contribute(
                new BetMessage("bet-1", "user-1", "UNKNOWN", new BigDecimal("100")));

        assertThat(result).isEmpty();
        verify(contributionRepository, never()).save(any());
    }

    @Test
    void evaluateRewardWinsWhenRollBelowChanceAndResetsPool() {
        Jackpot jackpot = fixedJackpot(); // 10% fixed chance
        jackpot.addToPool(new BigDecimal("500")); // pool 1500
        JackpotContribution contribution = new JackpotContribution(
                "bet-1", "user-1", "J_FIXED", new BigDecimal("100"),
                new BigDecimal("5.00"), new BigDecimal("1500"), Instant.now());

        when(contributionRepository.findFirstByBetIdOrderByCreatedAtDesc("bet-1"))
                .thenReturn(Optional.of(contribution));
        when(jackpotRepository.findById("J_FIXED")).thenReturn(Optional.of(jackpot));
        when(randomProvider.nextDouble()).thenReturn(0.05); // < 0.10 -> win

        RewardResponse response = service.evaluateReward("bet-1");

        assertThat(response.won()).isTrue();
        assertThat(response.rewardAmount()).isEqualByComparingTo("1500");
        assertThat(jackpot.getCurrentPoolValue()).isEqualByComparingTo("1000"); // reset to initial
        verify(rewardRepository).save(any(JackpotReward.class));
    }

    @Test
    void evaluateRewardDoesNotWinWhenRollAboveChance() {
        Jackpot jackpot = fixedJackpot();
        JackpotContribution contribution = new JackpotContribution(
                "bet-1", "user-1", "J_FIXED", new BigDecimal("100"),
                new BigDecimal("5.00"), new BigDecimal("1000"), Instant.now());

        when(contributionRepository.findFirstByBetIdOrderByCreatedAtDesc("bet-1"))
                .thenReturn(Optional.of(contribution));
        when(jackpotRepository.findById("J_FIXED")).thenReturn(Optional.of(jackpot));
        when(randomProvider.nextDouble()).thenReturn(0.5); // > 0.10 -> lose

        RewardResponse response = service.evaluateReward("bet-1");

        assertThat(response.won()).isFalse();
        assertThat(response.rewardAmount()).isNull();
        verify(rewardRepository, never()).save(any());
    }

    @Test
    void evaluateRewardThrowsWhenBetNotFound() {
        when(contributionRepository.findFirstByBetIdOrderByCreatedAtDesc("missing"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.evaluateReward("missing"))
                .isInstanceOf(BetNotFoundException.class);
    }

    private Jackpot fixedJackpot() {
        return new Jackpot("J_FIXED",
                new BigDecimal("1000"), new BigDecimal("10000"),
                ContributionType.FIXED, new BigDecimal("0.05"), new BigDecimal("0.05"),
                RewardType.FIXED, new BigDecimal("0.10"));
    }
}
