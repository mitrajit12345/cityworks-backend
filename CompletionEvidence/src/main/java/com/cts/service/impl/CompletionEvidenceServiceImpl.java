package com.cts.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.cts.dto.request.CreateCompletionEvidenceRequestDTO;
import com.cts.dto.response.CompletionEvidenceResponseDTO;
import com.cts.entity.CompletionEvidence;
import com.cts.exception.ResourceNotFoundException;
import com.cts.mapper.CompletionEvidenceMapper;
import com.cts.repository.CompletionEvidenceRepository;
import com.cts.service.ApiClient;
import com.cts.service.CompletionEvidenceService;

import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CompletionEvidenceServiceImpl implements CompletionEvidenceService {
	
	private final CompletionEvidenceRepository evidenceRepository;
	private final CompletionEvidenceMapper evidenceMapper;
	private final ApiClient apiClient;
	private final Logger logger = LoggerFactory.getLogger(CompletionEvidenceServiceImpl.class);

	/*
	 * @Auditable( action = "CREATE", resourceType = "Completion Evidence" )
	 */
	@Retry(name = "Completion-Service", fallbackMethod = "getDefaultWorkOrderDetails")
	@Override
	public CompletionEvidenceResponseDTO addCompletionEvidence(CreateCompletionEvidenceRequestDTO dto, Long uploadedBy) {
		
		apiClient.getWorkOrderDetails(dto.getWorkOrderId()).orElseThrow(() -> new ResourceNotFoundException("Work order not found"));
		
		CompletionEvidence evidence = evidenceMapper.toEntity(dto);
		evidence.setUploadedBy(uploadedBy);
		
		return evidenceMapper.toResponse(evidenceRepository.save(evidence));
	}

	/*
	 * @Auditable( action = "FETCH", resourceType = "Completion Evidence" )
	 */
	@Override
	public List<CompletionEvidenceResponseDTO> getAllCompletionEvidences() {
		List<CompletionEvidence> evidences = evidenceRepository.findAll();
		return evidences.stream()
				.map(evidenceMapper::toResponse)
				.toList();
	}

	/*
	 * @Auditable( action = "FETCH", resourceType = "Completion Evidence" )
	 */
	@Override
	public List<CompletionEvidenceResponseDTO> getEvidencesByWorkerId(Long workerId) {
		List<CompletionEvidence> evidences = evidenceRepository.findByUploadedBy(workerId);
		return evidences.stream()
				.map(evidenceMapper::toResponse)
				.toList();
	}

	/*
	 * @Auditable( action = "FETCH", resourceType = "Completion Evidence" )
	 */
	@Override
	public CompletionEvidenceResponseDTO getCompletionEvidenceById(Long id) {
		CompletionEvidence evidence = evidenceRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Evidence Id not Found "+id));
		return evidenceMapper.toResponse(evidence);
	}

	/*
	 * @Auditable( action = "DELETE", resourceType = "Completion Evidence" )
	 */
	@Override
	public CompletionEvidenceResponseDTO deleteCompletionById(Long id) {
		CompletionEvidence evidence = evidenceRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Evidence Id not Found "+id));
		evidenceRepository.delete(evidence);
		return evidenceMapper.toResponse(evidence);
	}
	
	public CompletionEvidenceResponseDTO getDefaultWorkOrderDetails(CreateCompletionEvidenceRequestDTO dto, Long uploadedBy, Throwable exception) {
		logger.info("Method Called");
		throw new ResourceNotFoundException("WorkOrder Not found id : "+dto.getWorkOrderId()); 
	}

	@Override
	public List<CompletionEvidenceResponseDTO> getEvidenceByWorkOrderId(Long id, String status) {
		List<CompletionEvidence> evidence = evidenceRepository.findByWorkOrderIdAndStatus(id,status);
		System.out.println(evidence);
		return evidence.stream().map(evidenceMapper::toResponse).toList(); 
	}

}
