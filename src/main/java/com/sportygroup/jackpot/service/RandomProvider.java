package com.sportygroup.jackpot.service;

import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Component;

/**
 * Indirection over random number generation so reward evaluation can be tested
 * deterministically.
 */
@Component
public class RandomProvider {

    /**
     * @return a value in the range [0, 1).
     */
    public double nextDouble() {
        return ThreadLocalRandom.current().nextDouble();
    }
}
