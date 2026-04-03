package com.project.finance.controller;

//package com.zorvyn.finance.controller;

import com.project.finance.dto.UserResponseDTO;
import com.project.finance.dto.UserRoleUpdateDTO;
import com.project.finance.dto.UserStatusUpdateDTO;
import com.project.finance.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')") // Secures the entire controller

public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<UserResponseDTO> updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody UserRoleUpdateDTO requestDTO) {
        UserResponseDTO response = userService.updateUserRole(id, requestDTO.getRole());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<UserResponseDTO> updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody UserStatusUpdateDTO requestDTO) {
        UserResponseDTO response = userService.updateUserStatus(id, requestDTO.getIsActive());
        return ResponseEntity.ok(response);
    }
}