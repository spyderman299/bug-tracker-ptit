package com.example.demo.controller;

import com.example.demo.config.CustomUserDetails;
import com.example.demo.model.dto.LabelDto;
import com.example.demo.model.request.CreateLabelReq;
import com.example.demo.service.LabelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth")
public class LabelController {

    @Autowired
    private LabelService labelService;

    @Operation(summary = "Lấy tất cả nhãn")
    @GetMapping("/api/labels")
    public ResponseEntity<List<LabelDto>> getAllLabels() {
        return ResponseEntity.ok(labelService.getAllLabels());
    }

    @Operation(summary = "Tạo nhãn mới")
    @PostMapping("/api/labels")
    public ResponseEntity<LabelDto> createLabel(@Valid @RequestBody CreateLabelReq req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(labelService.createLabel(req));
    }

    @Operation(summary = "Lấy nhãn của một bug")
    @GetMapping("/api/bugs/{bugId}/labels")
    public ResponseEntity<List<LabelDto>> getBugLabels(@PathVariable Integer bugId) {
        return ResponseEntity.ok(labelService.getBugLabels(bugId));
    }

    @Operation(summary = "Gắn nhãn vào bug")
    @PostMapping("/api/bugs/{bugId}/labels/{labelId}")
    public ResponseEntity<String> addLabel(
            @PathVariable Integer bugId,
            @PathVariable Integer labelId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        labelService.addLabelToBug(bugId, labelId, userDetails.getUser().getId());
        return ResponseEntity.ok("Label added");
    }

    @Operation(summary = "Gỡ nhãn khỏi bug")
    @DeleteMapping("/api/bugs/{bugId}/labels/{labelId}")
    public ResponseEntity<String> removeLabel(
            @PathVariable Integer bugId,
            @PathVariable Integer labelId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        labelService.removeLabelFromBug(bugId, labelId, userDetails.getUser().getId());
        return ResponseEntity.ok("Label removed");
    }
}