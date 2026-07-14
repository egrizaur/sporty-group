package com.sportygroup.jackpot.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "jackpot_contribution")
public class JackpotContribution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String betId;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String jackpotId;

    @Column(nullable = false)
    private BigDecimal stakeAmount;

    @Column(nullable = false)
    private BigDecimal contributionAmount;

    @Column(nullable = false)
    private BigDecimal currentJackpotAmount;

    @Column(nullable = false)
    private Instant createdAt;

    protected JackpotContribution() {
        // for JPA
    }

    public JackpotContribution(String betId,
                               String userId,
                               String jackpotId,
                               BigDecimal stakeAmount,
                               BigDecimal contributionAmount,
                               BigDecimal currentJackpotAmount,
                               Instant createdAt) {
        this.betId = betId;
        this.userId = userId;
        this.jackpotId = jackpotId;
        this.stakeAmount = stakeAmount;
        this.contributionAmount = contributionAmount;
        this.currentJackpotAmount = currentJackpotAmount;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getBetId() {
        return betId;
    }

    public String getUserId() {
        return userId;
    }

    public String getJackpotId() {
        return jackpotId;
    }

    public BigDecimal getStakeAmount() {
        return stakeAmount;
    }

    public BigDecimal getContributionAmount() {
        return contributionAmount;
    }

    public BigDecimal getCurrentJackpotAmount() {
        return currentJackpotAmount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
