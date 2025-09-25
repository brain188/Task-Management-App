package com.taskapp.task_management_app.repository;

import com.taskapp.task_management_app.model.TeamMember;
import com.taskapp.task_management_app.model.TeamMemberId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, TeamMemberId> {

}
