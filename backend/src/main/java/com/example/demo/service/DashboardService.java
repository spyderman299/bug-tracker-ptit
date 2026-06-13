package com.example.demo.service;

import com.example.demo.model.dto.DashboardDeveloperDto;
import com.example.demo.model.dto.DashboardPriorityDto;
import com.example.demo.model.dto.DashboardSummaryDto;

import java.util.List;

public interface DashboardService {
    DashboardSummaryDto getSummary(Integer workspaceId, Integer userId);
    DashboardPriorityDto getByPriority(Integer workspaceId, Integer userId);
    List<DashboardDeveloperDto> getByDeveloper(Integer workspaceId, Integer userId);
}