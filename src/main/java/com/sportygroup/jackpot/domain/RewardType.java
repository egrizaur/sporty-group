package com.sportygroup.jackpot.domain;

/**
 * Supported jackpot reward-chance configurations.
 * Add a new value here and a matching {@code RewardChanceStrategy} bean to
 * support additional reward behaviours.
 */
public enum RewardType {
    FIXED,
    VARIABLE
}
