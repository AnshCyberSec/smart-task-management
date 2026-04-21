package com.yourapp.taskmanager.mapper;

import com.yourapp.taskmanager.dto.request.TaskCreateRequestDto;
import com.yourapp.taskmanager.dto.request.TaskUpdateRequestDto;
import com.yourapp.taskmanager.dto.response.TaskResponseDto;
import com.yourapp.taskmanager.entity.Task;
import com.yourapp.taskmanager.entity.User;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public Task toEntity(TaskCreateRequestDto dto, User user) {
        if (dto == null) {
            return null;
        }

        Task task = new Task();
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setStatus(dto.getStatus());
        task.setPriority(dto.getPriority());
        task.setDueDate(dto.getDueDate());
        task.setUser(user);
        task.setAssignedTo(dto.getAssignedTo());

        return task;
    }

    public void updateEntity(Task task, TaskUpdateRequestDto dto) {
        if (dto == null) {
            return;
        }

        if (dto.getTitle() != null) {
            task.setTitle(dto.getTitle());
        }
        if (dto.getDescription() != null) {
            task.setDescription(dto.getDescription());
        }
        if (dto.getStatus() != null) {
            task.setStatus(dto.getStatus());
            if (dto.getStatus() == com.yourapp.taskmanager.enums.TaskStatus.COMPLETED && task.getCompletedAt() == null) {
                task.setCompletedAt(java.time.LocalDateTime.now());
            }
        }
        if (dto.getPriority() != null) {
            task.setPriority(dto.getPriority());
        }
        if (dto.getDueDate() != null) {
            task.setDueDate(dto.getDueDate());
        }
        if (dto.getAssignedTo() != null) {
            task.setAssignedTo(dto.getAssignedTo());
        }
    }

    public TaskResponseDto toResponseDto(Task task) {
        if (task == null) {
            return null;
        }

        TaskResponseDto dto = new TaskResponseDto();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());
        dto.setPriority(task.getPriority());
        dto.setDueDate(task.getDueDate());
        dto.setCompletedAt(task.getCompletedAt());
        dto.setAssignedTo(task.getAssignedTo());
        dto.setCreatedAt(task.getCreatedAt());
        dto.setUpdatedAt(task.getUpdatedAt());

        if (task.getUser() != null) {
            dto.setUserId(task.getUser().getId());
            dto.setUsername(task.getUser().getUsername());
        }

        return dto;
    }
}