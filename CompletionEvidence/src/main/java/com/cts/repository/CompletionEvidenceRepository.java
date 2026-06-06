package com.cts.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cts.entity.CompletionEvidence;

public interface CompletionEvidenceRepository extends JpaRepository<CompletionEvidence, Long> {
	
	List<CompletionEvidence> findByWorkOrderIdAndStatus(Long workOrderId, String status);
	
	List<CompletionEvidence> findByUploadedBy(Long uploadedBy);
	
}
