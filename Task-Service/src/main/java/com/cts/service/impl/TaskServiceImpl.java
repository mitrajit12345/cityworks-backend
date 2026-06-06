package com.cts.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.cts.dto.request.CreateTaskDto;
import com.cts.dto.request.UpdateTaskDto;
import com.cts.dto.response.CompletionEvidenceResponseDTO;
import com.cts.dto.response.TaskResponseDTO;
import com.cts.entity.Task;
import com.cts.exception.InvalidOperationException;
import com.cts.exception.ResourceNotFoundException;
import com.cts.exception.ServiceUnavailableException;
import com.cts.mapper.CreateTaskMapper;
import com.cts.mapper.ResponseTaskMapper;
import com.cts.mapper.UpdateTaskMapper;
import com.cts.repository.TaskRepository;
import com.cts.service.CompletionEvidenceClient;
import com.cts.service.TaskService;
import com.cts.service.WorkOrderClient;
import com.cts.service.WorkerClient;
import com.cts.api.ApiResponse;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.transaction.Transactional;

@Service
public class TaskServiceImpl implements TaskService {

    @Autowired TaskRepository taskRepository;
    @Autowired WorkOrderClient workOrderClient;
    @Autowired WorkerClient workerClient;
    @Autowired CompletionEvidenceClient evidenceClient;

    @CircuitBreaker(name = "Task-Service", fallbackMethod = "handleFallback")
    @Override
    public TaskResponseDTO createTask(CreateTaskDto createTaskDto) {
        workOrderClient.getWorkOrder(createTaskDto.getWorkOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Work order with id " + createTaskDto.getWorkOrderId() + " not found"));

        workerClient.getWorker(createTaskDto.getAssignedTo());

        Task task = CreateTaskMapper.toEntity(createTaskDto);
        taskRepository.save(task);
        return ResponseTaskMapper.toResponseDto(task);
    }

    @Override
    public TaskResponseDTO findTaskById(Long id) {
        Task task = taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task with id " + id + " not found"));
        return ResponseTaskMapper.toResponseDto(task);
    }

    @Override
    public Task findTaskEntityById(Long id) {
        return taskRepository.findByTaskIdAndDeletedFalse(id).orElseThrow(() -> new ResourceNotFoundException("Task with id " + id + " not found"));
    }

    @Override
    public List<TaskResponseDTO> findAllTasks() {
        List<Task> tasks = taskRepository.findAllByDeletedFalse().orElseThrow(() -> new ResourceNotFoundException("No tasks found"));
        return ResponseTaskMapper.toResponseDtoList(tasks);
    }

    @Override
    @Transactional
    public Task updateTaskById(Long id, UpdateTaskDto dto) {
        Task existingTask = findTaskEntityById(id);

        // ── EVIDENCE GATE ──────────────────────────────────────────────────
        if ("COMPLETED".equalsIgnoreCase(dto.getStatus())) {
            try {
                // Fetch the evidence
                ApiResponse<List<CompletionEvidenceResponseDTO>> response = 
                    evidenceClient.getEvidenceByWorkOrderId(existingTask.getWorkOrder(), "COMPLETED");

                // Check if evidence is missing or empty
                if (response == null || response.getData() == null || response.getData().isEmpty()) {
                    throw new InvalidOperationException(
                        "Cannot complete task: No completion evidence found for work order " + existingTask.getWorkOrder() + 
                        ". Ensure evidence is uploaded AND its status is set to 'COMPLETED'."
                    );
                }
            } catch (feign.FeignException e) {
                // If the Feign call fails (e.g., 401 Unauthorized or 404 Not Found), it will be caught here!
                System.err.println("❌ FEIGN ERROR IN TASK SERVICE: Status " + e.status());
                System.err.println("❌ Error details: " + e.contentUTF8());
                
                throw new InvalidOperationException(
                    "Cannot verify evidence due to service communication error (Status: " + e.status() + "). Please contact admin."
                );
            }
        }
        // ── END EVIDENCE GATE ──────────────────────────────────────────────

        UpdateTaskMapper.toEntity(existingTask, dto);
        return taskRepository.save(existingTask);
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        Task task = findTaskEntityById(id);
        if (task.isDeleted()) {
            throw new ResourceNotFoundException("Task with id " + id + " does not exist");
        }
        task.setDeleted(true);
        taskRepository.save(task);
    }

    @Override
    public List<TaskResponseDTO> findTaskByWorkerId(Long workerId) {
        List<Task> tasks = taskRepository.findAllByAssignedTo(workerId);
        if (tasks.isEmpty()) {
            throw new ResourceNotFoundException("No Task For this Worker");
        }
        return ResponseTaskMapper.toResponseDtoList(tasks);
    }

    public TaskResponseDTO handleFallback(CreateTaskDto createTaskDto, Throwable e) {
        System.out.println("Fallback triggered: " + e.getMessage());
        throw new ServiceUnavailableException("Task service is currently unavailable.");
    }
}