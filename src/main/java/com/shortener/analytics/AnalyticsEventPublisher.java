package com.shortener.analytics;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AnalyticsEventPublisher {
    private final KafkaTemplate<String, ClickEvent> kafkaTemplate;
    @Value("${app.analytics.kafka-topic:click-events}") private String topic;

    public void publish(ClickEvent event) {
        kafkaTemplate.send(topic, event.getShortCode(), event).whenComplete((res, ex) -> {
            if (ex != null) log.error("Failed to publish click event", ex);
        });
    }
}
