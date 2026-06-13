package com.example.demo.service;

import com.example.demo.model.dto.LabelDto;
import com.example.demo.model.request.CreateLabelReq;

import java.util.List;

public interface LabelService {
    List<LabelDto> getAllLabels();
    LabelDto createLabel(CreateLabelReq req);
    List<LabelDto> getBugLabels(Integer bugId);
    void addLabelToBug(Integer bugId, Integer labelId, Integer userId);
    void removeLabelFromBug(Integer bugId, Integer labelId, Integer userId);
}