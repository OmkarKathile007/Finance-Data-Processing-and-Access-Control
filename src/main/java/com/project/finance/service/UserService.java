package com.project.finance.service;



import com.project.finance.dto.UserRegistrationRequestDTO;
import com.project.finance.dto.UserResponseDTO;

public interface UserService {
    UserResponseDTO registerUser(UserRegistrationRequestDTO requestDTO);
}