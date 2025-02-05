package com.vk.rtsa.ingest;

import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class ProducerService {

    private final KafkaTemplate<String, Object> template;
    private final Schema schema;
    private final String topic;

    public ProducerService(
            KafkaTemplate<String, Object> template,
            Schema logSchema,
            @Value("${app.topics.raw:logs.raw}") String topic) {
        this.template = template;
        this.schema = logSchema;
        this.topic = topic;
    }

    public void send(LogDto dto) {
        GenericRecord rec = new GenericData.Record(schema);
        rec.put("timestamp", dto.timestamp());
        rec.put("app", dto.app());
        rec.put("region", dto.region());
        rec.put("level", dto.level());
        rec.put("message", dto.message());
        rec.put("traceId", dto.traceId());
        rec.put("spanId", dto.spanId());
        rec.put("latencyMs", dto.latencyMs());

        String key = dto.app() + "|" + dto.region();
        template.send(new ProducerRecord<>(topic, key, rec));
    }
}
