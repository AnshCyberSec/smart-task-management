package com.yourapp.taskmanager.controller;

import com.yourapp.taskmanager.dto.request.TaskCreateRequestDto;
import com.yourapp.taskmanager.dto.request.TaskUpdateRequestDto;
import com.yourapp.taskmanager.dto.response.ApiResponseDto;
import com.yourapp.taskmanager.dto.response.TaskResponseDto;
import com.yourapp.taskmanager.dto.response.PageResponseDto;
import com.yourapp.taskmanager.enums.TaskStatus;
import com.yourapp.taskmanager.enums.PriorityType;
import com.yourapp.taskmanager.service.TaskService;
import com.yourapp.taskmanager.security.CustomUserDetails;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<ApiResponseDto<TaskResponseDto>> createTask(
            @Valid @RequestBody TaskCreateRequestDto request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        TaskResponseDto task = taskService.createTask(request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.success(task, "Task created successfully"));
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<ApiResponseDto<TaskResponseDto>> getTaskById(
            @PathVariable Long taskId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        TaskResponseDto task = taskService.getTaskById(taskId, currentUser.getId());
        return ResponseEntity.ok(ApiResponseDto.success(task, "Task retrieved successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponseDto<PageResponseDto<TaskResponseDto>>> getAllTasks(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        PageResponseDto<TaskResponseDto> tasks = taskService.getAllTasksByUser(
                currentUser.getId(), page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponseDto.success(tasks, "Tasks retrieved successfully"));
    }

    @GetMapping("/filter")
    public ResponseEntity<ApiResponseDto<PageResponseDto<TaskResponseDto>>> getTasksWithFilters(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) PriorityType priority,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dueDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponseDto<TaskResponseDto> tasks = taskService.getTasksWithFilters(
                currentUser.getId(), status, priority, dueDate, page, size);
        return ResponseEntity.ok(ApiResponseDto.success(tasks, "Filtered tasks retrieved successfully"));
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<ApiResponseDto<TaskResponseDto>> updateTask(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskUpdateRequestDto request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        TaskResponseDto task = taskService.updateTask(taskId, currentUser.getId(), request);
        return ResponseEntity.ok(ApiResponseDto.success(task, "Task updated successfully"));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<ApiResponseDto<Void>> deleteTask(
            @PathVariable Long taskId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        taskService.deleteTask(taskId, currentUser.getId());
        return ResponseEntity.ok(ApiResponseDto.success(null, "Task deleted successfully"));
    }

    @PatchMapping("/{taskId}/status")
    public ResponseEntity<ApiResponseDto<TaskResponseDto>> updateTaskStatus(
            @PathVariable Long taskId,
            @RequestParam TaskStatus status,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        TaskResponseDto task = taskService.updateTaskStatus(taskId, currentUser.getId(), status);
        return ResponseEntity.ok(ApiResponseDto.success(task, "Task status updated successfully"));
    }

    @GetMapping("/stats/count")
    public ResponseEntity<ApiResponseDto<Long>> getTaskCount(
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        long count = taskService.getTaskCountByUser(currentUser.getId());
        return ResponseEntity.ok(ApiResponseDto.success(count, "Task count retrieved successfully"));
    }

    @GetMapping("/stats/status/{status}")
    public ResponseEntity<ApiResponseDto<Long>> getTaskCountByStatus(
            @PathVariable TaskStatus status,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        long count = taskService.getTaskCountByStatus(currentUser.getId(), status);
        return ResponseEntity.ok(ApiResponseDto.success(count, "Task count by status retrieved successfully"));
    }
}