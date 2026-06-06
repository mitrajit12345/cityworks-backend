package com.cts.workorderservice.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateWorkOrderResponseDTO {
	
	private Long workOrderId;
    private Long requestId;
    private Long assetId;
    private Long assignedWorkerId;
    private LocalDateTime assignedAt;
    private String status;

}
