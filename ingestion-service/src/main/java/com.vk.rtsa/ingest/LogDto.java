package com.vk.rtsa.ingest;

public record LogDto(
        long timestamp,
        String app,
        String region,
        String level,   // TRACE/DEBUG/INFO/WARN/ERROR
        String message,
        String traceId,
        String spanId,
        Integer latencyMs
) {}
