package com.example.demo.controller;

import com.example.demo.config.CustomUserDetails;
import com.example.demo.model.dto.ActivityLogDto;
import com.example.demo.service.ActivityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @Operation(summary = "Nhật ký hoạt động gần đây của workspace")
    @GetMapping("/api/workspaces/{workspaceId}/activities")
    public ResponseEntity<List<ActivityLogDto>> getWorkspaceActivities(
            @PathVariable Integer workspaceId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Integer userId = userDetails.getUser().getId();
        return ResponseEntity.ok(activityService.getWorkspaceActivities(workspaceId, userId));
    }
}