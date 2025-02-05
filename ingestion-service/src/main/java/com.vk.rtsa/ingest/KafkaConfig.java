package com.vk.rtsa.ingest;

import org.apache.avro.Schema;
import org.apache.avro.SchemaBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {
    @Bean
    public Schema logSchema() {
        // Keep same as LogEvent.avsc; handy to build GenericRecords
        return new Schema.Parser().parse(
            "{\n" +
            " \"type\":\"record\",\"name\":\"LogEvent\",\"namespace\":\"com.vk.rtsa.avro\",\n" +
            " \"fields\":[\n" +
            "  {\"name\":\"timestamp\",\"type\":\"long\"},\n" +
            "  {\"name\":\"app\",\"type\":\"string\"},\n" +
            "  {\"name\":\"region\",\"type\":\"string\"},\n" +
            "  {\"name\":\"level\",\"type\":{\"type\":\"enum\",\"name\":\"Level\",\"symbols\":[\"TRACE\",\"DEBUG\",\"INFO\",\"WARN\",\"ERROR\"]}},\n" +
            "  {\"name\":\"message\",\"type\":\"string\"},\n" +
            "  {\"name\":\"traceId\",\"type\":[\"null\",\"string\"],\"default\":null},\n" +
            "  {\"name\":\"spanId\",\"type\":[\"null\",\"string\"],\"default\":null},\n" +
            "  {\"name\":\"latencyMs\",\"type\":[\"null\",\"int\"],\"default\":null}\n" +
            " ]\n" +
            "}"
        );
    }
}
