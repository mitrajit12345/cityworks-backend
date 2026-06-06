package com.cts.service;

import java.util.List;

import com.cts.dto.request.CreateCompletionEvidenceRequestDTO;
import com.cts.dto.response.CompletionEvidenceResponseDTO;

public interface CompletionEvidenceService {
	
	CompletionEvidenceResponseDTO addCompletionEvidence(CreateCompletionEvidenceRequestDTO dto, Long uploadedBy);
	
	List<CompletionEvidenceResponseDTO> getAllCompletionEvidences();
	
	List<CompletionEvidenceResponseDTO> getEvidencesByWorkerId(Long workerId);
	
	CompletionEvidenceResponseDTO getCompletionEvidenceById(Long id);
	
	CompletionEvidenceResponseDTO deleteCompletionById(Long id);
	
	List<CompletionEvidenceResponseDTO> getEvidenceByWorkOrderId(Long id, String status);

}
