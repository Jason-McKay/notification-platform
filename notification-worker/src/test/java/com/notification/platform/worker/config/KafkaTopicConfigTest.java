package com.notification.platform.worker.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.notification.platform.common.event.Topics;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The worker declares the DLT as well as the main topic, with the same partition count, so
 * whichever application boots first creates both at the configured size.
 */
class KafkaTopicConfigTest {

  private final KafkaTopicConfig config = new KafkaTopicConfig();

  @BeforeEach
  void setTopicProperties() {
    ReflectionTestUtils.setField(config, "partitions", 3);
    ReflectionTestUtils.setField(config, "replicas", 1);
  }

  @Test
  void declaresTheDeadLetterTopicWithTheMainTopicPartitionCount() {
    NewTopic dlt = config.notificationRequestedDlt();

    assertThat(dlt.name()).isEqualTo(Topics.NOTIFICATION_REQUESTED_DLT);
    assertThat(dlt.numPartitions()).isEqualTo(3);
    assertThat(dlt.replicationFactor()).isEqualTo((short) 1);
  }

  @Test
  void declaresTheMainTopicWithTheConfiguredPartitions() {
    NewTopic main = config.notificationRequestedTopic();

    assertThat(main.name()).isEqualTo(Topics.NOTIFICATION_REQUESTED);
    assertThat(main.numPartitions()).isEqualTo(3);
    assertThat(main.replicationFactor()).isEqualTo((short) 1);
  }
}
