package com.example.demo.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ActivityLogDto {
    private Integer id;
    private Integer userId;
    private String userName;
    private Integer workspaceId;
    private String action;
    private LocalDateTime createdAt;
}