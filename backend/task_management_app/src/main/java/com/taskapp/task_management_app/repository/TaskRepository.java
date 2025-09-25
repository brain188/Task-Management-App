package com.taskapp.task_management_app.repository;

import com.taskapp.task_management_app.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("SELECT t FROM Task t WHERE (:status IS NULL OR t.status = :status) AND (:teamId IS NULL OR t.team.id = :teamId)")
    Page<Task> findByFilters(@Param("status") String status, 
                                    @Param("teamId") Long teamId, 
                                    Pageable pageable);

    @Query("SELECT t FROM Task t JOIN t.createdBy u WHERE u.id = :userId")
    Page<Task> findByCreatedBy(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT t FROM Task t JOIN UserTask ut ON t.id = ut.task.id WHERE ut.user.id = :userId")
    Page<Task> findByAssignedUser(@Param("userId") Long userId, Pageable pageable);
}
