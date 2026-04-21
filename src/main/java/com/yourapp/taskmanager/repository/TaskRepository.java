package com.yourapp.taskmanager.repository;

import com.yourapp.taskmanager.entity.Task;
import com.yourapp.taskmanager.enums.TaskStatus;
import com.yourapp.taskmanager.enums.PriorityType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findByUserId(Long userId, Pageable pageable);

    Page<Task> findByUserIdAndStatus(Long userId, TaskStatus status, Pageable pageable);

    Page<Task> findByUserIdAndPriority(Long userId, PriorityType priority, Pageable pageable);

    @Query("SELECT t FROM Task t WHERE t.user.id = :userId " +
            "AND (:status IS NULL OR t.status = :status) " +
            "AND (:priority IS NULL OR t.priority = :priority) " +
            "AND (CAST(:dueDate AS date) IS NULL OR DATE(t.dueDate) = :dueDate)")
    Page<Task> findTasksWithFilters(@Param("userId") Long userId,
                                    @Param("status") TaskStatus status,
                                    @Param("priority") PriorityType priority,
                                    @Param("dueDate") LocalDateTime dueDate,
                                    Pageable pageable);

    @Modifying
    @Query("UPDATE Task t SET t.status = :status, t.completedAt = :completedAt WHERE t.id = :taskId")
    void updateTaskStatus(@Param("taskId") Long taskId,
                          @Param("status") TaskStatus status,
                          @Param("completedAt") LocalDateTime completedAt);

    @Modifying
    @Query("UPDATE Task t SET t.deleted = true, t.deletedAt = CURRENT_TIMESTAMP WHERE t.id = :taskId")
    void softDeleteById(@Param("taskId") Long taskId);

    List<Task> findByDueDateBeforeAndStatusNot(LocalDateTime date, TaskStatus status);
}