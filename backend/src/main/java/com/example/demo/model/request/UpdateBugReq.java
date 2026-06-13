package com.example.demo.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateBugReq {

    @Schema(example = "Fix login validation", description = "Tiêu đề bug")
    private String title;

    @Schema(example = "Validate email format + show error message", description = "Mô tả chi tiết")
    private String description;

    @Pattern(regexp = "(^$|Low|Medium|High|Critical)", message = "Priority must be Low, Medium, High or Critical")
    @Schema(example = "High", description = "Độ ưu tiên: Low, Medium, High, Critical")
    private String priority;

    @Pattern(regexp = "(^$|Open|In Progress|Resolved|Closed)", message = "Invalid status")
    @Schema(example = "In Progress", description = "Trạng thái: Open, In Progress, Resolved, Closed")
    private String status;

    @Schema(example = "2", description = "ID người được giao xử lý")
    private Integer assigneeId;
}