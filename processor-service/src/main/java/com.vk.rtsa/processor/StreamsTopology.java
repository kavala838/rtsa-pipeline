package com.vk.rtsa.processor;

import io.apicurio.registry.serde.avro.AvroSerde;
import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.*;
import org.apache.kafka.streams.kstream.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class StreamsTopology {

    @Bean
    public Topology topology(
            @Value("${app.topics.raw}") String raw,
            @Value("${app.topics.agg}") String agg) {

        StreamsBuilder builder = new StreamsBuilder();

        // Value Serde for Avro GenericRecord
        var avroSerde = new AvroSerde<GenericRecord>();
        avroSerde.configure(java.util.Map.of(), false);

        KStream<String, GenericRecord> logs = builder.stream(raw,
                Consumed.with(Serdes.String(), avroSerde));

        // Filter ERRORs and aggregate by app over a tumbling 1-minute window
        logs
            .filter((k, v) -> v != null && "ERROR".equalsIgnoreCase(v.get("level").toString()))
            .groupBy((k, v) -> v.get("app").toString(), Grouped.with(Serdes.String(), avroSerde))
            .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofMinutes(1)))
            .count(Materialized.as("error-counts"))
            .toStream()
            .map((wk, count) -> KeyValue.pair(wk.key(), "{\"app\":\""+wk.key()+"\",\"windowStart\":"+wk.window().startTime().toEpochMilli()+",\"count\":"+count+"}"))
            .to(agg, Produced.with(Serdes.String(), Serdes.String()));

        return builder.build();
    }
}
