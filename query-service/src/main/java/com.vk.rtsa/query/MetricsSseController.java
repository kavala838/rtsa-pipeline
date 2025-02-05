package com.vk.rtsa.query;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.Map;
import java.util.Properties;

import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverOptions;

@RestController
public class MetricsSseController {

    private final Flux<String> stream;

    public MetricsSseController(
            @Value("${spring.kafka.bootstrap-servers}") String bootstrap,
            @Value("${app.topics.agg}") String topic) {

        var props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "metrics-sse-"+System.currentTimeMillis());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");

        var options = ReceiverOptions.<String,String>create(props).subscription(java.util.List.of(topic));
        this.stream = KafkaReceiver.create(options)
                .receive()
                .map(rec -> rec.value())
                .onErrorResume(e -> Flux.empty());
    }

    @GetMapping(value="/metrics/stream", produces=MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> sse() {
        return stream.timeout(Duration.ofSeconds(30)).onErrorResume(e -> Flux.empty());
    }
}
