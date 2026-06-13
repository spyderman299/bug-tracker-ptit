package com.example.demo.service;

import com.example.demo.entity.Bug;
import com.example.demo.entity.BugHistory;
import com.example.demo.entity.Comment;
import com.example.demo.entity.Label;
import com.example.demo.entity.Member;
import com.example.demo.entity.WorkspaceUser;
import com.example.demo.exception.ForbiddenException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.dto.BugDto;
import com.example.demo.model.dto.BugHistoryDto;
import com.example.demo.model.dto.CommentDto;
import com.example.demo.model.dto.LabelDto;
import com.example.demo.model.request.CreateBugReq;
import com.example.demo.model.request.CreateCommentReq;
import com.example.demo.model.request.UpdateBugReq;
import com.example.demo.repository.BugHistoryRepository;
import com.example.demo.repository.BugLabelRepository;
import com.example.demo.repository.BugRepository;
import com.example.demo.repository.CommentRepository;
import com.example.demo.repository.LabelRepository;
import com.example.demo.repository.MemberRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkspaceRepository;
import com.example.demo.repository.WorkspaceUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class BugServiceImpl implements BugService {

    @Autowired
    private BugRepository bugRepository;

    @Autowired
    private BugHistoryRepository bugHistoryRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private WorkspaceRepository workspaceRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkspaceUserRepository workspaceUserRepository;

    @Autowired
    private BugLabelRepository bugLabelRepository;

    @Autowired
    private LabelRepository labelRepository;

    @Autowired
    private ActivityService activityService;

    private String getMemberName(Integer userId) {
        if (userId == null) return null;
        return memberRepository.findByUserId(userId)
                .map(Member::getFullName)
                .orElse("Unknown");
    }

    private boolean isSystemAdmin(Integer userId) {
        return userRepository.findById(userId)
                .map(u -> "ADMIN".equalsIgnoreCase(u.getRole()))
                .orElse(false);
    }

    private void checkWorkspaceMember(Integer workspaceId, Integer userId) {
        if (isSystemAdmin(userId)) return;
        if (workspaceUserRepository.findByWorkspaceIdAndUserId(workspaceId, userId).isEmpty()) {
            throw new ForbiddenException("Bạn không phải là thành viên của workspace này");
        }
    }

    private void checkCanAssign(Integer workspaceId, Integer userId) {
        if (isSystemAdmin(userId)) return;
        WorkspaceUser wu = workspaceUserRepository.findByWorkspaceIdAndUserId(workspaceId, userId).orElse(null);
        boolean isManager = wu != null && "Manager".equalsIgnoreCase(wu.getRole());
        if (!isManager) {
            throw new ForbiddenException("Chỉ Manager hoặc Admin mới có quyền gán hoặc thay đổi người xử lý.");
        }
    }

    private void checkAssigneeIsMember(Integer workspaceId, Integer assigneeId) {
        if (workspaceUserRepository.findByWorkspaceIdAndUserId(workspaceId, assigneeId).isEmpty()) {
            throw new ForbiddenException("Người được giao xử lý phải là thành viên của workspace này");
        }
    }

    private List<LabelDto> getLabels(Integer bugId) {
        return bugLabelRepository.findByBugId(bugId).stream()
                .map(bl -> labelRepository.findById(bl.getLabelId()).orElse(null))
                .filter(l -> l != null)
                .map(l -> new LabelDto(l.getId(), l.getName(), l.getColor()))
                .collect(Collectors.toList());
    }

    private BugDto toDto(Bug bug) {
        BugDto dto = new BugDto();
        dto.setId(bug.getId());
        dto.setWorkspaceId(bug.getWorkspaceId());
        dto.setTitle(bug.getTitle());
        dto.setDescription(bug.getDescription());
        dto.setPriority(bug.getPriority());
        dto.setStatus(bug.getStatus());
        dto.setReporterId(bug.getReporterId());
        dto.setReporterName(getMemberName(bug.getReporterId()));
        dto.setAssigneeId(bug.getAssigneeId());
        dto.setAssigneeName(getMemberName(bug.getAssigneeId()));
        dto.setLabels(getLabels(bug.getId()));
        dto.setCreatedAt(bug.getCreatedAt());
        dto.setUpdatedAt(bug.getUpdatedAt());
        return dto;
    }

    private BugHistoryDto toHistoryDto(BugHistory bh) {
        BugHistoryDto dto = new BugHistoryDto();
        dto.setId(bh.getId());
        dto.setBugId(bh.getBugId());
        dto.setUpdatedBy(bh.getUpdatedBy());
        dto.setUpdatedByName(getMemberName(bh.getUpdatedBy()));
        dto.setOldStatus(bh.getOldStatus());
        dto.setNewStatus(bh.getNewStatus());
        dto.setChangeLog(bh.getChangeLog());
        dto.setCreatedAt(bh.getCreatedAt());
        return dto;
    }

    private CommentDto toCommentDto(Comment c) {
        CommentDto dto = new CommentDto();
        dto.setId(c.getId());
        dto.setBugId(c.getBugId());
        dto.setUserId(c.getUserId());
        dto.setUserName(getMemberName(c.getUserId()));
        dto.setText(c.getText());
        dto.setCreatedAt(c.getCreatedAt());
        memberRepository.findByUserId(c.getUserId())
                .ifPresent(m -> dto.setUserAvatar(m.getAvatar()));
        return dto;
    }

    @Override
    public List<BugDto> getBugsByWorkspace(Integer workspaceId, Integer userId) {
        if (!workspaceRepository.existsById(workspaceId)) {
            throw new NotFoundException("Workspace not found");
        }
        checkWorkspaceMember(workspaceId, userId);
        return bugRepository.findByWorkspaceId(workspaceId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public BugDto getBugById(Integer bugId, Integer userId) {
        Bug bug = bugRepository.findById(bugId)
                .orElseThrow(() -> new NotFoundException("Bug not found"));
        checkWorkspaceMember(bug.getWorkspaceId(), userId);
        return toDto(bug);
    }

    @Override
    @Transactional
    public BugDto createBug(Integer workspaceId, CreateBugReq req, Integer reporterId) {
        if (!workspaceRepository.existsById(workspaceId)) {
            throw new NotFoundException("Workspace not found");
        }
        checkWorkspaceMember(workspaceId, reporterId);

        if (req.getAssigneeId() != null) {
            checkCanAssign(workspaceId, reporterId);
            checkAssigneeIsMember(workspaceId, req.getAssigneeId());
        }

        Bug bug = new Bug();
        bug.setWorkspaceId(workspaceId);
        bug.setTitle(req.getTitle());
        bug.setDescription(req.getDescription());
        bug.setPriority((req.getPriority() != null && !req.getPriority().isBlank()) ? req.getPriority() : "Medium");
        bug.setStatus((req.getStatus() != null && !req.getStatus().isBlank()) ? req.getStatus() : "Open");
        bug.setReporterId(reporterId);
        bug.setAssigneeId(req.getAssigneeId());
        bug = bugRepository.save(bug);

        activityService.log(reporterId, workspaceId, "Tạo bug \"" + bug.getTitle() + "\"");
        return toDto(bug);
    }

    @Override
    @Transactional
    public BugDto updateBug(Integer bugId, UpdateBugReq req, Integer updatedByUserId) {
        Bug bug = bugRepository.findById(bugId)
                .orElseThrow(() -> new NotFoundException("Bug not found"));

        checkWorkspaceMember(bug.getWorkspaceId(), updatedByUserId);

        String oldStatus = bug.getStatus();
        List<String> changes = new ArrayList<>();

        if (req.getTitle() != null && !req.getTitle().equals(bug.getTitle())) {
            changes.add("Tiêu đề: \"" + bug.getTitle() + "\" → \"" + req.getTitle() + "\"");
            bug.setTitle(req.getTitle());
        }
        if (req.getDescription() != null && !req.getDescription().equals(bug.getDescription())) {
            changes.add("Cập nhật mô tả");
            bug.setDescription(req.getDescription());
        }
        if (req.getPriority() != null && !req.getPriority().isBlank()
                && !req.getPriority().equals(bug.getPriority())) {
            changes.add("Độ ưu tiên: " + bug.getPriority() + " → " + req.getPriority());
            bug.setPriority(req.getPriority());
        }
        if (req.getStatus() != null && !req.getStatus().isBlank()
                && !req.getStatus().equals(bug.getStatus())) {
            changes.add("Trạng thái: " + bug.getStatus() + " → " + req.getStatus());
            bug.setStatus(req.getStatus());
        }
        if (req.getAssigneeId() != null && !req.getAssigneeId().equals(bug.getAssigneeId())) {
            checkCanAssign(bug.getWorkspaceId(), updatedByUserId);
            checkAssigneeIsMember(bug.getWorkspaceId(), req.getAssigneeId());
            changes.add("Người xử lý: " + getMemberName(bug.getAssigneeId())
                    + " → " + getMemberName(req.getAssigneeId()));
            bug.setAssigneeId(req.getAssigneeId());
        }

        bug = bugRepository.save(bug);

        // Ghi lịch sử cho MỌI thay đổi, không chỉ status
        if (!changes.isEmpty()) {
            String log = String.join("; ", changes);
            BugHistory history = new BugHistory();
            history.setBugId(bug.getId());
            history.setUpdatedBy(updatedByUserId);
            history.setOldStatus(oldStatus);
            history.setNewStatus(bug.getStatus());
            history.setChangeLog(log);
            bugHistoryRepository.save(history);

            activityService.log(updatedByUserId, bug.getWorkspaceId(),
                    "Cập nhật bug #" + bug.getId() + ": " + log);
        }

        return toDto(bug);
    }

    @Override
    @Transactional
    public void deleteBug(Integer bugId, Integer userId) {
        Bug bug = bugRepository.findById(bugId)
                .orElseThrow(() -> new NotFoundException("Bug not found"));

        if (!isSystemAdmin(userId)) {
            WorkspaceUser wu = workspaceUserRepository
                    .findByWorkspaceIdAndUserId(bug.getWorkspaceId(), userId).orElse(null);
            boolean isManager = wu != null && "Manager".equalsIgnoreCase(wu.getRole());
            if (!isManager) {
                throw new ForbiddenException("Chỉ Admin hoặc Manager mới có quyền xoá bug. Developer và Tester chỉ có thể đổi trạng thái.");
            }
        }

        Integer wsId = bug.getWorkspaceId();
        String title = bug.getTitle();
        bugRepository.delete(bug);
        activityService.log(userId, wsId, "Xoá bug \"" + title + "\"");
    }

    @Override
    public List<BugHistoryDto> getBugHistory(Integer bugId, Integer userId) {
        Bug bug = bugRepository.findById(bugId)
                .orElseThrow(() -> new NotFoundException("Bug not found"));
        checkWorkspaceMember(bug.getWorkspaceId(), userId);
        return bugHistoryRepository.findByBugIdOrderByCreatedAtAsc(bugId)
                .stream()
                .map(this::toHistoryDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<CommentDto> getComments(Integer bugId, Integer userId) {
        Bug bug = bugRepository.findById(bugId)
                .orElseThrow(() -> new NotFoundException("Bug not found"));
        checkWorkspaceMember(bug.getWorkspaceId(), userId);
        return commentRepository.findByBugIdOrderByCreatedAtAsc(bugId)
                .stream()
                .map(this::toCommentDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CommentDto addComment(Integer bugId, CreateCommentReq req, Integer userId) {
        Bug bug = bugRepository.findById(bugId)
                .orElseThrow(() -> new NotFoundException("Bug not found"));

        checkWorkspaceMember(bug.getWorkspaceId(), userId);

        Comment comment = new Comment();
        comment.setBugId(bugId);
        comment.setUserId(userId);
        comment.setText(req.getText());
        comment.setCreatedAt(LocalDateTime.now());
        comment = commentRepository.save(comment);

        activityService.log(userId, bug.getWorkspaceId(), "Bình luận vào bug #" + bugId);
        return toCommentDto(comment);
    }
}