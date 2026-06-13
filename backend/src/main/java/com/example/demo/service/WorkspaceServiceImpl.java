package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.entity.Workspace;
import com.example.demo.entity.WorkspaceUser;
import com.example.demo.exception.DuplicateRecordException;
import com.example.demo.exception.ForbiddenException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.dto.WorkspaceDto;
import com.example.demo.model.dto.WorkspaceMemberDto;
import com.example.demo.model.request.AddMemberReq;
import com.example.demo.model.request.CreateWorkspaceReq;
import com.example.demo.repository.MemberRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkspaceRepository;
import com.example.demo.repository.WorkspaceUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class WorkspaceServiceImpl implements WorkspaceService {

    @Autowired
    private WorkspaceRepository workspaceRepository;

    @Autowired
    private WorkspaceUserRepository workspaceUserRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private ActivityService activityService;

    private boolean isSystemAdmin(Integer userId) {
        return userRepository.findById(userId)
                .map(u -> "ADMIN".equalsIgnoreCase(u.getRole()))
                .orElse(false);
    }

    // Bất kỳ thành viên nào (hoặc Admin) đều được đọc
    private void checkWorkspaceMember(Integer workspaceId, Integer userId) {
        if (isSystemAdmin(userId)) return;
        if (workspaceUserRepository.findByWorkspaceIdAndUserId(workspaceId, userId).isEmpty()) {
            throw new ForbiddenException("Bạn không phải là thành viên của workspace này");
        }
    }

    // Chỉ Manager của workspace (hoặc Admin hệ thống) mới được thao tác quản trị
    private void checkManagerRole(Integer workspaceId, Integer userId) {
        if (isSystemAdmin(userId)) return;
        WorkspaceUser wu = workspaceUserRepository.findByWorkspaceIdAndUserId(workspaceId, userId).orElse(null);
        boolean isManager = wu != null && "Manager".equalsIgnoreCase(wu.getRole());
        if (!isManager) {
            throw new ForbiddenException("Chỉ Admin hoặc Manager của dự án mới có quyền thực hiện hành động này");
        }
    }

    private WorkspaceDto toDto(Workspace ws, Integer currentUserId) {
        WorkspaceDto dto = new WorkspaceDto();
        dto.setId(ws.getId());
        dto.setName(ws.getName());
        dto.setDescription(ws.getDescription());
        dto.setCreatedAt(ws.getCreatedAt());
        if (currentUserId != null) {
            workspaceUserRepository.findByWorkspaceIdAndUserId(ws.getId(), currentUserId)
                    .ifPresent(wu -> dto.setMyRole(wu.getRole()));
        }
        return dto;
    }

    private WorkspaceMemberDto toMemberDto(WorkspaceUser wu) {
        WorkspaceMemberDto dto = new WorkspaceMemberDto();
        dto.setUserId(wu.getUserId());
        dto.setRole(wu.getRole());

        userRepository.findById(wu.getUserId()).ifPresent(u -> dto.setEmail(u.getEmail()));
        memberRepository.findByUserId(wu.getUserId()).ifPresent(m -> {
            dto.setName(m.getFullName());
            dto.setAvatar(m.getAvatar());
            dto.setPhone(m.getPhone());
        });
        return dto;
    }

    @Override
    public List<WorkspaceDto> getMyWorkspaces(Integer userId) {
        // ADMIN hệ thống được xem toàn bộ workspace của mọi người
        if (isSystemAdmin(userId)) {
            return workspaceRepository.findAll().stream()
                    .map(ws -> toDto(ws, userId))
                    .collect(Collectors.toList());
        }
        List<WorkspaceUser> wuList = workspaceUserRepository.findByUserId(userId);
        return wuList.stream()
                .map(wu -> workspaceRepository.findById(wu.getWorkspaceId())
                        .map(ws -> toDto(ws, userId))
                        .orElse(null))
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }

    @Override
    public WorkspaceDto getWorkspaceById(Integer id, Integer userId) {
        Workspace ws = workspaceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Workspace not found"));
        checkWorkspaceMember(id, userId);
        return toDto(ws, userId);
    }

    @Override
    @Transactional
    public WorkspaceDto createWorkspace(CreateWorkspaceReq req, Integer creatorUserId) {
        Workspace ws = new Workspace();
        ws.setName(req.getName());
        ws.setDescription(req.getDescription());
        ws = workspaceRepository.save(ws);

        WorkspaceUser wu = new WorkspaceUser();
        wu.setWorkspaceId(ws.getId());
        wu.setUserId(creatorUserId);
        wu.setRole("Manager");
        workspaceUserRepository.save(wu);

        activityService.log(creatorUserId, ws.getId(), "Tạo workspace \"" + ws.getName() + "\"");
        return toDto(ws, creatorUserId);
    }

    @Override
    @Transactional
    public void deleteWorkspace(Integer id, Integer userId) {
        checkManagerRole(id, userId);
        Workspace ws = workspaceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Workspace not found"));
        workspaceRepository.delete(ws);
    }

    @Override
    public List<WorkspaceMemberDto> getMembers(Integer workspaceId, Integer requesterId) {
        if (!workspaceRepository.existsById(workspaceId)) {
            throw new NotFoundException("Workspace not found");
        }
        checkWorkspaceMember(workspaceId, requesterId);
        return workspaceUserRepository.findByWorkspaceId(workspaceId)
                .stream()
                .map(this::toMemberDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public WorkspaceMemberDto addMember(Integer workspaceId, AddMemberReq req, Integer requesterId) {
        checkManagerRole(workspaceId, requesterId);
        if (!workspaceRepository.existsById(workspaceId)) {
            throw new NotFoundException("Workspace not found");
        }
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new NotFoundException("User not found with email: " + req.getEmail()));

        if (workspaceUserRepository.findByWorkspaceIdAndUserId(workspaceId, user.getId()).isPresent()) {
            throw new DuplicateRecordException("User is already a member of this workspace");
        }

        WorkspaceUser wu = new WorkspaceUser();
        wu.setWorkspaceId(workspaceId);
        wu.setUserId(user.getId());
        wu.setRole(req.getRole());
        workspaceUserRepository.save(wu);

        activityService.log(requesterId, workspaceId,
                "Thêm " + req.getEmail() + " vào dự án với vai trò " + req.getRole());
        return toMemberDto(wu);
    }

    @Override
    @Transactional
    public void removeMember(Integer workspaceId, Integer userId, Integer requesterId) {
        checkManagerRole(workspaceId, requesterId);
        workspaceUserRepository.findByWorkspaceIdAndUserId(workspaceId, userId)
                .orElseThrow(() -> new NotFoundException("Member not found in this workspace"));
        workspaceUserRepository.deleteByWorkspaceIdAndUserId(workspaceId, userId);
        activityService.log(requesterId, workspaceId, "Xoá thành viên (userId=" + userId + ") khỏi dự án");
    }

    @Override
    @Transactional
    public void updateMemberRole(Integer workspaceId, Integer userId, String newRole, Integer requesterId) {
        checkManagerRole(workspaceId, requesterId);
        if (!"Manager".equals(newRole) && !"Developer".equals(newRole) && !"Tester".equals(newRole)) {
            throw new ForbiddenException("Vai trò phải là Manager, Developer hoặc Tester");
        }
        // Không cho Manager tự đổi vai trò của chính mình để tránh trường hợp
        // Manager duy nhất tự hạ cấp khiến workspace không còn người quản lý.
        if (userId.equals(requesterId) && !isSystemAdmin(requesterId)) {
            throw new ForbiddenException("Bạn không thể tự thay đổi vai trò của chính mình trong dự án");
        }
        WorkspaceUser wu = workspaceUserRepository.findByWorkspaceIdAndUserId(workspaceId, userId)
                .orElseThrow(() -> new NotFoundException("Member not found in this workspace"));
        wu.setRole(newRole);
        workspaceUserRepository.save(wu);
        activityService.log(requesterId, workspaceId,
                "Đổi vai trò thành viên (userId=" + userId + ") thành " + newRole);
    }
}