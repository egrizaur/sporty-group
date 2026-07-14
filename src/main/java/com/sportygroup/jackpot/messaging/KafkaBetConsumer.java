package com.sportygroup.jackpot.messaging;

import com.sportygroup.jackpot.dto.BetMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Real Kafka consumer for the {@code jackpot-bets} topic, active when
 * {@code jackpot.kafka.enabled=true}.
 */
@Component
@ConditionalOnProperty(name = "jackpot.kafka.enabled", havingValue = "true")
public class KafkaBetConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaBetConsumer.class);

    private final BetEventProcessor processor;

    public KafkaBetConsumer(BetEventProcessor processor) {
        this.processor = processor;
    }

    @KafkaListener(topics = TopicNames.JACKPOT_BETS, groupId = "${spring.kafka.consumer.group-id}")
    public void onBet(BetMessage bet) {
        log.info("Consumed from topic '{}': {}", TopicNames.JACKPOT_BETS, bet);
        processor.process(bet);
    }
}
