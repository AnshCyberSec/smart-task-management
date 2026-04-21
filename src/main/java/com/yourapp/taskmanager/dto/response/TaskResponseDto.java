package com.yourapp.taskmanager.dto.response;

import com.yourapp.taskmanager.enums.PriorityType;
import com.yourapp.taskmanager.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponseDto {
    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private PriorityType priority;
    private LocalDateTime dueDate;
    private LocalDateTime completedAt;
    private Long userId;
    private String username;
    private Long assignedTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}