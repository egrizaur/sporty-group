package com.sportygroup.jackpot.domain;

/**
 * Supported jackpot contribution configurations.
 * Add a new value here and a matching {@code ContributionStrategy} bean to
 * support additional contribution behaviours.
 */
public enum ContributionType {
    FIXED,
    VARIABLE
}
