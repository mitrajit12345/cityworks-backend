package com.cts.service;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.cts.api.ApiResponse;
import com.cts.dto.response.CompletionEvidenceResponseDTO;
import com.cts.config.FeignClientInterceptor; // Import your interceptor

// CRITICAL FIX: Add the configuration parameter here!
@FeignClient(name = "COMPLETIONEVIDENCE", configuration = FeignClientInterceptor.class)
public interface CompletionEvidenceClient {
    
    @GetMapping("/api/completion_evidence/work-order")
    ApiResponse<List<CompletionEvidenceResponseDTO>> getEvidenceByWorkOrderId(
        @RequestParam("workOrderId") Long workOrderId, 
        @RequestParam("status") String status
    );
}