package com.sportygroup.jackpot.messaging;

import com.sportygroup.jackpot.dto.BetMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Default (mock) publisher used when Kafka is disabled. It logs the payload as
 * required by the assignment and immediately hands the bet to the same processor
 * the real consumer uses, so the end-to-end flow works without a broker.
 */
@Component
@ConditionalOnProperty(name = "jackpot.kafka.enabled", havingValue = "false", matchIfMissing = true)
public class LoggingBetEventPublisher implements BetEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LoggingBetEventPublisher.class);

    private final BetEventProcessor processor;

    public LoggingBetEventPublisher(BetEventProcessor processor) {
        this.processor = processor;
    }

    @Override
    public void publish(BetMessage bet) {
        log.info("[MOCK KAFKA] Publishing to topic '{}': {}", TopicNames.JACKPOT_BETS, bet);
        processor.process(bet);
    }
}
