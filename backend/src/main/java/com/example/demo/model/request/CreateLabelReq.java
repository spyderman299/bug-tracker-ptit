package com.example.demo.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateLabelReq {

    @NotBlank(message = "Label name is required")
    @Schema(example = "Urgent", description = "Tên nhãn")
    private String name;

    @Pattern(regexp = "(^$|#([A-Fa-f0-9]{6}))", message = "Color must be a hex code like #ff0000")
    @Schema(example = "#a855f7", description = "Màu nhãn dạng hex (tuỳ chọn)")
    private String color;
}