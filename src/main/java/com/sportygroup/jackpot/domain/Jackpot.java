package com.sportygroup.jackpot.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;

/**
 * A jackpot holds both its configuration (how it contributes and rewards) and
 * its live pool state. The pool grows with every contributing bet and is reset
 * to {@link #initialPoolValue} whenever it is won.
 */
@Entity
@Table(name = "jackpot")
public class Jackpot {

    @Id
    private String id;

    @Column(nullable = false)
    private BigDecimal initialPoolValue;

    @Column(nullable = false)
    private BigDecimal currentPoolValue;

    /**
     * Reference pool size used by variable strategies. As the current pool moves
     * from the initial value towards this limit, the variable contribution rate
     * decreases and the variable reward chance increases (reaching 100% at the
     * limit).
     */
    @Column(nullable = false)
    private BigDecimal poolLimit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContributionType contributionType;

    /** Base contribution rate as a fraction of the bet amount (e.g. 0.05 = 5%). */
    @Column(nullable = false)
    private BigDecimal contributionRate;

    /** Lower bound of the contribution rate for variable configurations. */
    @Column(nullable = false)
    private BigDecimal contributionRateFloor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RewardType rewardType;

    /** Base reward chance as a fraction (e.g. 0.01 = 1%). */
    @Column(nullable = false)
    private BigDecimal rewardBaseChance;

    @Version
    private Long version;

    protected Jackpot() {
        // for JPA
    }

    public Jackpot(String id,
                   BigDecimal initialPoolValue,
                   BigDecimal poolLimit,
                   ContributionType contributionType,
                   BigDecimal contributionRate,
                   BigDecimal contributionRateFloor,
                   RewardType rewardType,
                   BigDecimal rewardBaseChance) {
        this.id = id;
        this.initialPoolValue = initialPoolValue;
        this.currentPoolValue = initialPoolValue;
        this.poolLimit = poolLimit;
        this.contributionType = contributionType;
        this.contributionRate = contributionRate;
        this.contributionRateFloor = contributionRateFloor;
        this.rewardType = rewardType;
        this.rewardBaseChance = rewardBaseChance;
    }

    public void addToPool(BigDecimal amount) {
        this.currentPoolValue = this.currentPoolValue.add(amount);
    }

    public void resetPool() {
        this.currentPoolValue = this.initialPoolValue;
    }

    public String getId() {
        return id;
    }

    public BigDecimal getInitialPoolValue() {
        return initialPoolValue;
    }

    public BigDecimal getCurrentPoolValue() {
        return currentPoolValue;
    }

    public BigDecimal getPoolLimit() {
        return poolLimit;
    }

    public ContributionType getContributionType() {
        return contributionType;
    }

    public BigDecimal getContributionRate() {
        return contributionRate;
    }

    public BigDecimal getContributionRateFloor() {
        return contributionRateFloor;
    }

    public RewardType getRewardType() {
        return rewardType;
    }

    public BigDecimal getRewardBaseChance() {
        return rewardBaseChance;
    }
}
