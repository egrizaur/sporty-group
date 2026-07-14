package com.sportygroup.jackpot.config;

import com.sportygroup.jackpot.messaging.TopicNames;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Auto-creates the {@code jackpot-bets} topic when running against a real broker.
 */
@Configuration
@ConditionalOnProperty(name = "jackpot.kafka.enabled", havingValue = "true")
public class KafkaTopicConfig {

    @Bean
    public NewTopic jackpotBetsTopic() {
        return TopicBuilder.name(TopicNames.JACKPOT_BETS)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
