package com.taskapp.task_management_app.repository;

import com.taskapp.task_management_app.model.Task;
import com.taskapp.task_management_app.model.UserTask;
import com.taskapp.task_management_app.model.UserTaskId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserTaskRepository extends JpaRepository<UserTask, UserTaskId> {

    void deleteByTask(Task task);

}
