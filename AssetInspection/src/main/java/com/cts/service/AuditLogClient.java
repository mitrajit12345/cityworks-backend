package com.cts.service;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.cts.config.FeignClientConfig; // Import the configuration!

// ✅ CRITICAL FIX: Added configuration = FeignClientConfig.class
@FeignClient(name = "audit-log-service", configuration = FeignClientConfig.class)
public interface AuditLogClient {

    @PostMapping("/api/audit-logs")
    void createLog(@RequestBody Map<String, Object> payload);
}