package com.yourapp.taskmanager.dto.request;

import com.yourapp.taskmanager.enums.PriorityType;
import com.yourapp.taskmanager.enums.TaskStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskCreateRequestDto {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title cannot exceed 200 characters")
    private String title;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    @NotNull(message = "Status is required")
    private TaskStatus status = TaskStatus.PENDING;

    @NotNull(message = "Priority is required")
    private PriorityType priority = PriorityType.MEDIUM;

    @Future(message = "Due date must be in future")
    private LocalDateTime dueDate;

    private Long assignedTo;
}