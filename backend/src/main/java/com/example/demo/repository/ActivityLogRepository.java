package com.example.demo.repository;

import com.example.demo.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Integer> {
    List<ActivityLog> findTop50ByWorkspaceIdOrderByCreatedAtDesc(Integer workspaceId);
    List<ActivityLog> findTop50ByUserIdOrderByCreatedAtDesc(Integer userId);
}