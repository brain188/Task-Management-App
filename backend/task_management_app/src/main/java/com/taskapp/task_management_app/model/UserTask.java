package com.taskapp.task_management_app.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_tasks")
@IdClass(UserTaskId.class)
@Data
public class UserTask {

    @Id
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Id
    @ManyToOne
    @JoinColumn(name = "task_id")
    private Task task;
    
    @Column(name = "assigned_at")
    private LocalDateTime assignedAt = LocalDateTime.now();

}
