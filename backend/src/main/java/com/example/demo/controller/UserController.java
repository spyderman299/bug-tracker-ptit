package com.example.demo.controller;

import com.example.demo.config.CustomUserDetails;
import com.example.demo.exception.ForbiddenException;
import com.example.demo.model.dto.UserDto;
import com.example.demo.model.request.UpdateUserReq;
import com.example.demo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/users")
@RestController
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    @Autowired
    public UserService userService;

    @Operation(summary = "Danh sách user (chỉ ADMIN)")
    @GetMapping("")
    public ResponseEntity<List<UserDto>> getListUser() {
        return ResponseEntity.status(HttpStatus.OK).body(userService.getListUser());
    }

    @Operation(summary = "Lấy thông tin user theo id")
    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Integer id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @Operation(summary = "Cập nhật user (chỉ chính chủ hoặc ADMIN)")
    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(
            @Valid @RequestBody UpdateUserReq req,
            @PathVariable Integer id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        boolean isAdmin = "ADMIN".equalsIgnoreCase(userDetails.getUser().getRole());
        boolean isSelf = userDetails.getUser().getId().equals(id);
        if (!isAdmin && !isSelf) {
            throw new ForbiddenException("Bạn chỉ có thể cập nhật thông tin của chính mình");
        }
        return ResponseEntity.ok(userService.updateUser(req, id));
    }

    @Operation(summary = "Xoá user theo id (chỉ ADMIN)")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("Delete success");
    }
}