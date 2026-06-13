package com.example.demo.service;

import com.example.demo.entity.ActivityLog;
import com.example.demo.entity.Member;
import com.example.demo.exception.ForbiddenException;
import com.example.demo.model.dto.ActivityLogDto;
import com.example.demo.repository.ActivityLogRepository;
import com.example.demo.repository.MemberRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkspaceUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivityServiceImpl implements ActivityService {

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private WorkspaceUserRepository workspaceUserRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MemberRepository memberRepository;

    private boolean isSystemAdmin(Integer userId) {
        return userRepository.findById(userId)
                .map(u -> "ADMIN".equalsIgnoreCase(u.getRole()))
                .orElse(false);
    }

    @Override
    public void log(Integer userId, Integer workspaceId, String action) {
        // Ghi log không được phép làm hỏng luồng chính
        try {
            ActivityLog a = new ActivityLog();
            a.setUserId(userId);
            a.setWorkspaceId(workspaceId);
            a.setAction(action);
            activityLogRepository.save(a);
        } catch (Exception ignored) {
        }
    }

    @Override
    public List<ActivityLogDto> getWorkspaceActivities(Integer workspaceId, Integer requesterId) {
        if (!isSystemAdmin(requesterId)
                && workspaceUserRepository.findByWorkspaceIdAndUserId(workspaceId, requesterId).isEmpty()) {
            throw new ForbiddenException("Bạn không phải là thành viên của workspace này");
        }
        return activityLogRepository.findTop50ByWorkspaceIdOrderByCreatedAtDesc(workspaceId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private ActivityLogDto toDto(ActivityLog a) {
        ActivityLogDto dto = new ActivityLogDto();
        dto.setId(a.getId());
        dto.setUserId(a.getUserId());
        dto.setWorkspaceId(a.getWorkspaceId());
        dto.setAction(a.getAction());
        dto.setCreatedAt(a.getCreatedAt());
        dto.setUserName(memberRepository.findByUserId(a.getUserId())
                .map(Member::getFullName).orElse("Unknown"));
        return dto;
    }
}