package com.project.finance.service;



import com.project.finance.dto.UserRegistrationRequestDTO;
import com.project.finance.dto.UserResponseDTO;

import java.util.List;

public interface UserService {
    UserResponseDTO registerUser(UserRegistrationRequestDTO requestDTO);
    List<UserResponseDTO> getAllUsers();


    UserResponseDTO updateUserRole(Long userId, com.project.finance.model.Role newRole);
    UserResponseDTO updateUserStatus(Long userId, boolean isActive);
}