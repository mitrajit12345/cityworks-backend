package com.cts.servicerequest.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.cts.servicerequest.api.ApiResponse;
import com.cts.servicerequest.client.CitizenServiceClient;
import com.cts.servicerequest.client.WorkOrderClient;
import com.cts.servicerequest.dto.ServiceRequestDTO;
import com.cts.servicerequest.entity.ServiceRequest;
import com.cts.servicerequest.exception.ResourceNotFoundException;
import com.cts.servicerequest.mapper.ServiceRequestMapper;
import com.cts.servicerequest.repository.ServiceRequestRepository;
import com.cts.servicerequest.security.CustomUserDetails;
import com.cts.servicerequest.service.ServiceRequestService;

import feign.FeignException;

@Service
public class ServiceRequestServiceImpl implements ServiceRequestService {

    private final ServiceRequestRepository requestRepository;
    private final ServiceRequestMapper mapper;
    private final CitizenServiceClient citizenServiceClient;
    private final WorkOrderClient workOrderClient; // NEW: Injected WorkOrderClient
    

    public ServiceRequestServiceImpl(ServiceRequestRepository requestRepository,
                                     ServiceRequestMapper mapper,
                                     CitizenServiceClient citizenServiceClient,
                                     WorkOrderClient workOrderClient) { // UPDATED CONSTRUCTOR
        this.requestRepository = requestRepository;
        this.mapper = mapper;
        this.citizenServiceClient = citizenServiceClient;
        this.workOrderClient = workOrderClient;
    }

    // ----------------------------------------------------------------
    // CREATE – CITIZEN only (enforced at controller via @PreAuthorize)
    // ----------------------------------------------------------------
    @Override
    public ServiceRequestDTO createRequest(ServiceRequestDTO dto) {
        final Object authentication = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        final CustomUserDetails userDetails = (CustomUserDetails) authentication;
        citizenServiceClient.getAssetById(dto.getAssetId());
        ServiceRequest entity = mapper.toEntity(dto);
        entity.setCitizenId(userDetails.getUserId());
        entity.setStatus("PENDING");
        entity.setSubmittedAt(LocalDateTime.now());
        ServiceRequest saved = requestRepository.save(entity);
        return mapper.toDTO(saved);
    }

    // ----------------------------------------------------------------
    // READ ALL – SUPERVISOR / ADMIN only
    // ----------------------------------------------------------------
    @Override
    public List<ServiceRequestDTO> getAllRequests() {
        return requestRepository.findAll()
            .stream()
            .map(mapper::toDTO)
            .collect(Collectors.toList());
    }

    // ----------------------------------------------------------------
    // READ BY ID – any authenticated user
    // ----------------------------------------------------------------
    @Override
    public ServiceRequestDTO getById(Long id) {
        ServiceRequest entity = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found with id: " + id));
        return mapper.toDTO(entity);
    }

    // ----------------------------------------------------------------
    // APPROVE – SUPERVISOR only
    // ----------------------------------------------------------------
    @Override
    public ServiceRequestDTO approveRequest(Long id) {
        ServiceRequest entity = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found with id: " + id));
        entity.setStatus("APPROVED");
        return mapper.toDTO(requestRepository.save(entity));
    }

    // ----------------------------------------------------------------
    // REJECT – SUPERVISOR only
    // ----------------------------------------------------------------
    @Override
    public ServiceRequestDTO rejectRequest(Long id) {
        ServiceRequest entity = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found with id: " + id));
        entity.setStatus("REJECTED");
        return mapper.toDTO(requestRepository.save(entity));
    }

    // ----------------------------------------------------------------
    // RESOLVE – Checks Work Order Status before resolving
    // ----------------------------------------------------------------
    @Override
    public ServiceRequestDTO resolveRequest(Long id) {
        ServiceRequest entity = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found with id: " + id));

        // ── WORK ORDER COMPLETION GATE ────────────────────────────────────
        try {
            ApiResponse<Map<String, Object>> response = workOrderClient.getWorkOrderByRequestId(id);
            Map<String, Object> workOrderData = response.getData();

            if (workOrderData == null || !workOrderData.containsKey("status")) {
                throw new IllegalStateException("Could not verify work order status. Invalid data received.");
            }

            String woStatus = (String) workOrderData.get("status");
            if (!"COMPLETED".equalsIgnoreCase(woStatus)) {
                throw new IllegalStateException(
                    "Cannot resolve service request: The associated Work Order must be COMPLETED first. Current status is: " + woStatus);
            }

        } catch (FeignException.NotFound e) {
            throw new IllegalStateException("Cannot resolve: No Work Order has been created for this Service Request yet.");
        } catch (FeignException e) {
            throw new IllegalStateException("Cannot reach Work Order Service to verify status. Please try again later.");
        }
        // ── END GATE ──────────────────────────────────────────────────────

        entity.setStatus("RESOLVED");
        entity.setResolvedAt(LocalDateTime.now());
        return mapper.toDTO(requestRepository.save(entity));
    }

    // ----------------------------------------------------------------
    // GET ALL BY CITIZEN ID – CITIZEN only (own requests)
    // ----------------------------------------------------------------
    @Override
    public List<ServiceRequestDTO> getAllByCitizenId(Long citizenId) {
        return requestRepository.findAllByCitizenId(citizenId)
                .stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    // ----------------------------------------------------------------
    // DELETE – ADMIN only
    // ----------------------------------------------------------------
    @Override
    public void delete(Long id) {
        ServiceRequest entity = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found with id: " + id));
        requestRepository.delete(entity);
    }
}