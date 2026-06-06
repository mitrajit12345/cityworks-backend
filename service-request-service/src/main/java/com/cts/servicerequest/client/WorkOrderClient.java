package com.cts.servicerequest.client;
import com.cts.servicerequest.api.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "WORK-ORDER-SERVICE") 
public interface WorkOrderClient {

    @GetMapping("/api/workorders/request/{requestId}")
    ApiResponse<Map<String, Object>> getWorkOrderByRequestId(@PathVariable("requestId") Long requestId);
}