package com.cts.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompletionEvidenceResponseDTO {
    private Long evidenceId;
    private Long workOrderId;
    private String fileURI;
    private String uploadedAt;
    private String status;
    private Long uploadedBy;
}