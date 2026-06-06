package com.cts.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cts.api.ApiResponse;
import com.cts.dto.request.CreateCompletionEvidenceRequestDTO;
import com.cts.dto.response.CompletionEvidenceResponseDTO;
import com.cts.security.JwtUtil;
import com.cts.service.CompletionEvidenceService;

import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/completion_evidence")
@Validated
public class CompletionEvidenceController {
	
	@Autowired
	private CompletionEvidenceService evidenceService;
	
	@Autowired
	private JwtUtil jwtUtil;
	
	private Long getCurrentUserId() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String token = (String) auth.getCredentials();
		return jwtUtil.extractUserId(token);
	}
	
	private String getCurrentUserRole() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return auth.getAuthorities().stream()
				.findFirst()
				.map(a -> a.getAuthority().replace("ROLE_", ""))
				.orElse("");
	}
	
	@PreAuthorize("hasRole('WORKER')")
	@PostMapping
	public ResponseEntity<?> addCompletionEvidence(@RequestBody CreateCompletionEvidenceRequestDTO dto){
		Long uploadedBy = getCurrentUserId();
		CompletionEvidenceResponseDTO responseDto = evidenceService.addCompletionEvidence(dto, uploadedBy);
		
		return ResponseEntity.ok(ApiResponse.<CompletionEvidenceResponseDTO>builder()
				.status("SUCCESS")
				.message("Evidence Created Successfully")
				.data(responseDto)
				.build()
				);
	}
	
	@PreAuthorize("hasAnyRole('SUPERVISOR', 'ADMIN', 'WORKER')")
    @GetMapping
    public ResponseEntity<?> getAllCompletionEvidences(){
        String role = getCurrentUserRole();
        Long currentUserId = getCurrentUserId();
        
        List<CompletionEvidenceResponseDTO> dtos;

        if ("WORKER".equals(role)) {
            // Workers ONLY see their own evidence
            dtos = evidenceService.getEvidencesByWorkerId(currentUserId);
        } else {
            // Admins and Supervisors see EVERYTHING
            dtos = evidenceService.getAllCompletionEvidences();
        }
        
        return ResponseEntity.ok(ApiResponse.<List<CompletionEvidenceResponseDTO>>builder()
                .status("FOUND")
                .message("Evidences Retrieved Successfully")
                .data(dtos)
                .build());
    }
	
	@PreAuthorize("hasRole('WORKER')")
	@GetMapping("/my-evidences")
	public ResponseEntity<?> getMyEvidences(){
		Long workerId = getCurrentUserId();
		List<CompletionEvidenceResponseDTO> dtos = evidenceService.getEvidencesByWorkerId(workerId);
		
		return ResponseEntity.ok(ApiResponse.<List<CompletionEvidenceResponseDTO>>builder()
				.status("FOUND")
				.message("Your Evidences Retrieved Successfully")
				.data(dtos)
				.build());
	}
	
	@PreAuthorize("hasRole('SUPERVISOR') or hasRole('WORKER') or hasRole('ADMIN')")
	@GetMapping("/{id}")
	public ResponseEntity<?> getCompletionEvidenceById(@PathVariable @Positive(message = "id should be Positive") Long id){
		CompletionEvidenceResponseDTO dto = evidenceService.getCompletionEvidenceById(id);
		
		// Workers can only see their own evidence
		String role = getCurrentUserRole();
		if ("WORKER".equals(role) && !dto.getUploadedBy().equals(getCurrentUserId())) {
			return ResponseEntity.status(403).body(ApiResponse.<String>builder()
					.status("FORBIDDEN")
					.message("You can only view your own evidence")
					.build());
		}
		
		return ResponseEntity.ok(ApiResponse.<CompletionEvidenceResponseDTO>builder()
				.status("FOUND")
				.message("Evidence Retrived Successfully")
				.data(dto)
				.build());
	}
	
	@PreAuthorize("hasRole('SUPERVISOR')")
	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteCompletionById(@PathVariable @Positive(message = "id should be Positive") Long id){
		CompletionEvidenceResponseDTO dto = evidenceService.deleteCompletionById(id);
		
		return ResponseEntity.ok(ApiResponse.<CompletionEvidenceResponseDTO>builder()
				.status("DELETED")
				.message("Evidence deleted Successfully")
				.data(dto)
				.build());
	}
	
	@PreAuthorize("hasAnyRole('SUPERVISOR','WORKER') or hasRole('ADMIN')")
	@GetMapping("/work-order")
	public ResponseEntity<?> getEvidenceByWorkOrderId(
	    @RequestParam("workOrderId") Long workOrderId, // Match the client's parameter name
	    @RequestParam("status") String status) {       // Match the client's parameter name
	    
	    List<CompletionEvidenceResponseDTO> dto = evidenceService.getEvidenceByWorkOrderId(workOrderId, status);
	    
	    return ResponseEntity.ok(ApiResponse.<List<CompletionEvidenceResponseDTO>>builder()
	            .status("FOUND")
	            .message("Evidence Found")
	            .data(dto)
	            .build());
	}

}
