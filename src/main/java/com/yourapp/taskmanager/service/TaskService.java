package com.yourapp.taskmanager.service;

import com.yourapp.taskmanager.dto.request.TaskCreateRequestDto;
import com.yourapp.taskmanager.dto.request.TaskUpdateRequestDto;
import com.yourapp.taskmanager.dto.response.TaskResponseDto;
import com.yourapp.taskmanager.dto.response.PageResponseDto;
import com.yourapp.taskmanager.enums.TaskStatus;
import com.yourapp.taskmanager.enums.PriorityType;

import java.time.LocalDateTime;

public interface TaskService {

    TaskResponseDto createTask(TaskCreateRequestDto request, Long userId);

    TaskResponseDto getTaskById(Long taskId, Long userId);

    PageResponseDto<TaskResponseDto> getAllTasksByUser(Long userId, int page, int size, String sortBy, String sortDir);

    PageResponseDto<TaskResponseDto> getTasksWithFilters(Long userId, TaskStatus status, PriorityType priority,
                                                         LocalDateTime dueDate, int page, int size);

    TaskResponseDto updateTask(Long taskId, Long userId, TaskUpdateRequestDto request);

    void deleteTask(Long taskId, Long userId);

    TaskResponseDto updateTaskStatus(Long taskId, Long userId, TaskStatus status);

    long getTaskCountByUser(Long userId);

    long getTaskCountByStatus(Long userId, TaskStatus status);
}