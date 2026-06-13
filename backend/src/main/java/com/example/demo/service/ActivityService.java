package com.example.demo.service;

import com.example.demo.model.dto.ActivityLogDto;

import java.util.List;

public interface ActivityService {
    void log(Integer userId, Integer workspaceId, String action);
    List<ActivityLogDto> getWorkspaceActivities(Integer workspaceId, Integer requesterId);
}