package com.vk.rtsa.alert;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.StringRedisTemplate;
import java.time.Duration;
@Service
public class AlertConsumer {
  private final ObjectMapper mapper = new ObjectMapper();
  private final StringRedisTemplate redis;
  public AlertConsumer(StringRedisTemplate redis){ this.redis = redis; }

  @KafkaListener(topics = "logs.agg.error_rate", groupId = "alerting")
  public void onMetric(String msg) throws Exception {
    JsonNode n = mapper.readTree(msg);
    String app = n.get("app").asText();
    long count = n.get("count").asLong();
    if(count > 50 && redis.opsForValue().setIfAbsent("alerted:"+app,"1")){
      System.out.println("⚠️ ALERT: "+app+" crossed threshold with "+count+" errors/min");
      redis.expire("alerted:"+app, Duration.ofMinutes(5));
    }
  }
}
