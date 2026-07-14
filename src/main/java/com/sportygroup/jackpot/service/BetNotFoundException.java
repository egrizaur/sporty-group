package com.sportygroup.jackpot.service;

public class BetNotFoundException extends RuntimeException {

    public BetNotFoundException(String betId) {
        super("No contribution found for bet: " + betId);
    }
}
