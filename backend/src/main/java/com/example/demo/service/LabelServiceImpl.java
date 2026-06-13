package com.example.demo.service;

import com.example.demo.entity.Bug;
import com.example.demo.entity.BugLabel;
import com.example.demo.entity.Label;
import com.example.demo.exception.DuplicateRecordException;
import com.example.demo.exception.ForbiddenException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.dto.LabelDto;
import com.example.demo.model.request.CreateLabelReq;
import com.example.demo.repository.BugLabelRepository;
import com.example.demo.repository.BugRepository;
import com.example.demo.repository.LabelRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkspaceUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LabelServiceImpl implements LabelService {

    @Autowired
    private LabelRepository labelRepository;

    @Autowired
    private BugLabelRepository bugLabelRepository;

    @Autowired
    private BugRepository bugRepository;

    @Autowired
    private WorkspaceUserRepository workspaceUserRepository;

    @Autowired
    private UserRepository userRepository;

    private LabelDto toDto(Label l) {
        return new LabelDto(l.getId(), l.getName(), l.getColor());
    }

    private void checkWorkspaceMember(Integer workspaceId, Integer userId) {
        boolean admin = userRepository.findById(userId)
                .map(u -> "ADMIN".equalsIgnoreCase(u.getRole())).orElse(false);
        if (!admin && workspaceUserRepository.findByWorkspaceIdAndUserId(workspaceId, userId).isEmpty()) {
            throw new ForbiddenException("Bạn không phải là thành viên của workspace này");
        }
    }

    @Override
    public List<LabelDto> getAllLabels() {
        return labelRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public LabelDto createLabel(CreateLabelReq req) {
        if (labelRepository.existsByName(req.getName())) {
            throw new DuplicateRecordException("Nhãn '" + req.getName() + "' đã tồn tại");
        }
        Label l = new Label();
        l.setName(req.getName());
        l.setColor((req.getColor() == null || req.getColor().isBlank()) ? "#6c757d" : req.getColor());
        return toDto(labelRepository.save(l));
    }

    @Override
    public List<LabelDto> getBugLabels(Integer bugId) {
        if (!bugRepository.existsById(bugId)) {
            throw new NotFoundException("Bug not found");
        }
        return bugLabelRepository.findByBugId(bugId).stream()
                .map(bl -> labelRepository.findById(bl.getLabelId()).orElse(null))
                .filter(l -> l != null)
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addLabelToBug(Integer bugId, Integer labelId, Integer userId) {
        Bug bug = bugRepository.findById(bugId)
                .orElseThrow(() -> new NotFoundException("Bug not found"));
        checkWorkspaceMember(bug.getWorkspaceId(), userId);
        if (!labelRepository.existsById(labelId)) {
            throw new NotFoundException("Label not found");
        }
        if (!bugLabelRepository.existsByBugIdAndLabelId(bugId, labelId)) {
            bugLabelRepository.save(new BugLabel(bugId, labelId));
        }
    }

    @Override
    @Transactional
    public void removeLabelFromBug(Integer bugId, Integer labelId, Integer userId) {
        Bug bug = bugRepository.findById(bugId)
                .orElseThrow(() -> new NotFoundException("Bug not found"));
        checkWorkspaceMember(bug.getWorkspaceId(), userId);
        bugLabelRepository.deleteByBugIdAndLabelId(bugId, labelId);
    }
}