package com.notification.platform.worker.config;

import java.util.List;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.MicrometerProducerListener;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The worker builds its own producer factory, so Boot's Kafka metrics customizer never sees
 * it. The Micrometer listener has to be on that factory or {@code kafka_producer_*} is absent.
 */
class KafkaProducerConfigTest {

  @Test
  void bindsAMicrometerProducerListener() {
    DefaultKafkaProducerFactory<?, ?> factory =
        (DefaultKafkaProducerFactory<?, ?>) template(new KafkaProperties()).getProducerFactory();

    assertThat(factory.getListeners())
        .singleElement()
        .isInstanceOf(MicrometerProducerListener.class);
  }

  @Test
  void keepsTheBoundConfiguration() {
    KafkaProperties properties = new KafkaProperties();
    properties.setBootstrapServers(List.of("broker-1:9092"));

    assertThat(template(properties).getProducerFactory().getConfigurationProperties())
        .containsEntry(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, List.of("broker-1:9092"));
  }

  private static KafkaTemplate<String, Object> template(KafkaProperties properties) {
    return new KafkaProducerConfig().kafkaTemplate(properties, new SimpleMeterRegistry());
  }
}
