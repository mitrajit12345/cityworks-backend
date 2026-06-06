package com.cts.workorderservice.dto.request;

import jakarta.validation.constraints.NotNull;

public class CreateWorkOrderRequest {

    @NotNull(message = "Request ID is required")
    private Long requestId;

    @NotNull(message = "Worker ID is required")
    private Long workerId;


    public CreateWorkOrderRequest() {
    }

    public CreateWorkOrderRequest(Long requestId, Long workerId) {
        this.requestId = requestId;
        this.workerId = workerId;
    }


    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public Long getWorkerId() {
        return workerId;
    }

    public void setWorkerId(Long workerId) {
        this.workerId = workerId;
    }
}
