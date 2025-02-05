package com.vk.rtsa.ingest;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ingest")
public class IngestController {

    private final ProducerService producer;

    public IngestController(ProducerService producer) { this.producer = producer; }

    @PostMapping("/log")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void ingest(@RequestBody LogDto dto) {
        producer.send(dto);
    }
}
