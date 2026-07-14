package com.sportygroup.jackpot.config;

import com.sportygroup.jackpot.domain.ContributionType;
import com.sportygroup.jackpot.domain.Jackpot;
import com.sportygroup.jackpot.domain.RewardType;
import com.sportygroup.jackpot.repository.JackpotRepository;
import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds a couple of jackpots on startup so the API is usable immediately. Each
 * jackpot starts with a configurable initial pool value and demonstrates one of
 * the supported contribution/reward configurations.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final JackpotRepository jackpotRepository;

    public DataSeeder(JackpotRepository jackpotRepository) {
        this.jackpotRepository = jackpotRepository;
    }

    @Override
    public void run(String... args) {
        if (jackpotRepository.count() > 0) {
            return;
        }

        // Fixed contribution (5% of stake) + fixed 10% reward chance.
        jackpotRepository.save(new Jackpot(
                "JACKPOT_FIXED",
                new BigDecimal("1000.00"),
                new BigDecimal("10000.00"),
                ContributionType.FIXED,
                new BigDecimal("0.05"),
                new BigDecimal("0.05"),
                RewardType.FIXED,
                new BigDecimal("0.10")));

        // Variable contribution (starts at 10%, decays to 1% as pool fills) +
        // variable reward chance (starts at 1%, reaches 100% at the pool limit).
        jackpotRepository.save(new Jackpot(
                "JACKPOT_VARIABLE",
                new BigDecimal("1000.00"),
                new BigDecimal("5000.00"),
                ContributionType.VARIABLE,
                new BigDecimal("0.10"),
                new BigDecimal("0.01"),
                RewardType.VARIABLE,
                new BigDecimal("0.01")));

        log.info("Seeded {} jackpots", jackpotRepository.count());
    }
}
