package com.yourapp.taskmanager.service.impl;

import com.yourapp.taskmanager.dto.request.TaskCreateRequestDto;
import com.yourapp.taskmanager.dto.request.TaskUpdateRequestDto;
import com.yourapp.taskmanager.dto.response.TaskResponseDto;
import com.yourapp.taskmanager.dto.response.PageResponseDto;
import com.yourapp.taskmanager.entity.Task;
import com.yourapp.taskmanager.entity.User;
import com.yourapp.taskmanager.enums.TaskStatus;
import com.yourapp.taskmanager.enums.PriorityType;
import com.yourapp.taskmanager.exception.BadRequestException;
import com.yourapp.taskmanager.exception.ResourceNotFoundException;
import com.yourapp.taskmanager.exception.UnauthorizedException;
import com.yourapp.taskmanager.mapper.TaskMapper;
import com.yourapp.taskmanager.repository.TaskRepository;
import com.yourapp.taskmanager.repository.UserRepository;
import com.yourapp.taskmanager.service.TaskService;
import com.yourapp.taskmanager.util.PaginationUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;

    public TaskServiceImpl(TaskRepository taskRepository,
                           UserRepository userRepository,
                           TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    public TaskResponseDto createTask(TaskCreateRequestDto request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Task task = taskMapper.toEntity(request, user);
        task.setCreatedBy(user.getUsername());

        if (request.getAssignedTo() != null && !request.getAssignedTo().equals(userId)) {
            User assignedUser = userRepository.findById(request.getAssignedTo())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getAssignedTo()));
            task.setAssignedTo(assignedUser.getId());
        }

        Task savedTask = taskRepository.save(task);
        log.info("Task created successfully: {} for user: {}", savedTask.getTitle(), user.getEmail());

        return taskMapper.toResponseDto(savedTask);
    }

    @Override
    public TaskResponseDto getTaskById(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        if (!task.getUser().getId().equals(userId) &&
                (task.getAssignedTo() == null || !task.getAssignedTo().equals(userId))) {
            throw new UnauthorizedException("You don't have permission to view this task");
        }

        if (task.isDeleted()) {
            throw new ResourceNotFoundException("Task", "id", taskId);
        }

        return taskMapper.toResponseDto(task);
    }

    @Override
    public PageResponseDto<TaskResponseDto> getAllTasksByUser(Long userId, int page, int size,
                                                              String sortBy, String sortDir) {
        Pageable pageable = PaginationUtil.createPageable(page, size, sortBy, sortDir);
        Page<Task> taskPage = taskRepository.findByUserId(userId, pageable);

        // Filter out soft deleted tasks and convert to DTO
        List<TaskResponseDto> taskDtos = taskPage.getContent()
                .stream()
                .filter(task -> !task.isDeleted())
                .map(taskMapper::toResponseDto)
                .collect(Collectors.toList());

        // Create new Page object with filtered content
        Page<TaskResponseDto> responsePage = new PageImpl<>(taskDtos, pageable, taskDtos.size());

        return PaginationUtil.toPageResponse(responsePage);
    }

    @Override
    public PageResponseDto<TaskResponseDto> getTasksWithFilters(Long userId, TaskStatus status,
                                                                PriorityType priority, LocalDateTime dueDate,
                                                                int page, int size) {
        Pageable pageable = PaginationUtil.createPageable(page, size);
        Page<Task> taskPage = taskRepository.findTasksWithFilters(userId, status, priority, dueDate, pageable);

        // Filter out soft deleted tasks and convert to DTO
        List<TaskResponseDto> taskDtos = taskPage.getContent()
                .stream()
                .filter(task -> !task.isDeleted())
                .map(taskMapper::toResponseDto)
                .collect(Collectors.toList());

        // Create new Page object with filtered content
        Page<TaskResponseDto> responsePage = new PageImpl<>(taskDtos, pageable, taskDtos.size());

        return PaginationUtil.toPageResponse(responsePage);
    }

    @Override
    public TaskResponseDto updateTask(Long taskId, Long userId, TaskUpdateRequestDto request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        if (!task.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to update this task");
        }

        taskMapper.updateEntity(task, request);
        task.setUpdatedBy(task.getUser().getUsername());

        Task updatedTask = taskRepository.save(task);
        log.info("Task updated successfully: {}", updatedTask.getTitle());

        return taskMapper.toResponseDto(updatedTask);
    }

    @Override
    public void deleteTask(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        if (!task.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to delete this task");
        }

        task.softDelete();
        taskRepository.save(task);

        log.info("Task soft deleted successfully: {}", task.getTitle());
    }

    @Override
    public TaskResponseDto updateTaskStatus(Long taskId, Long userId, TaskStatus status) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        if (!task.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to update this task");
        }

        task.setStatus(status);

        if (status == TaskStatus.COMPLETED) {
            task.setCompletedAt(LocalDateTime.now());
        } else {
            task.setCompletedAt(null);
        }

        Task updatedTask = taskRepository.save(task);
        log.info("Task status updated to {}: {}", status, updatedTask.getTitle());

        return taskMapper.toResponseDto(updatedTask);
    }

    @Override
    public long getTaskCountByUser(Long userId) {
        return taskRepository.findByUserId(userId, Pageable.unpaged())
                .getContent()
                .stream()
                .filter(task -> !task.isDeleted())
                .count();
    }

    @Override
    public long getTaskCountByStatus(Long userId, TaskStatus status) {
        return taskRepository.findByUserIdAndStatus(userId, status, Pageable.unpaged())
                .getContent()
                .stream()
                .filter(task -> !task.isDeleted())
                .count();
    }
}