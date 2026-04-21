package com.yourapp.taskmanager.dto.request;

import com.yourapp.taskmanager.enums.PriorityType;
import com.yourapp.taskmanager.enums.TaskStatus;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskUpdateRequestDto {

    @Size(max = 200, message = "Title cannot exceed 200 characters")
    private String title;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    private TaskStatus status;

    private PriorityType priority;

    private LocalDateTime dueDate;

    private Long assignedTo;
}