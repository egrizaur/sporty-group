package com.sportygroup.jackpot.messaging;

import com.sportygroup.jackpot.dto.BetMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Real Kafka publisher, active when {@code jackpot.kafka.enabled=true}. Keys the
 * message by jackpot id so all bets for a jackpot land on the same partition.
 */
@Component
@ConditionalOnProperty(name = "jackpot.kafka.enabled", havingValue = "true")
public class KafkaBetEventPublisher implements BetEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaBetEventPublisher.class);

    private final KafkaTemplate<String, BetMessage> kafkaTemplate;

    public KafkaBetEventPublisher(KafkaTemplate<String, BetMessage> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publish(BetMessage bet) {
        log.info("Publishing to topic '{}': {}", TopicNames.JACKPOT_BETS, bet);
        kafkaTemplate.send(TopicNames.JACKPOT_BETS, bet.jackpotId(), bet);
    }
}
