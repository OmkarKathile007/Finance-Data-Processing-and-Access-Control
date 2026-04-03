package com.project.finance.service.impl;



import com.project.finance.dto.UserRegistrationRequestDTO;
import com.project.finance.dto.UserResponseDTO;
import com.project.finance.model.User;
import com.project.finance.repository.UserRepository;
import com.project.finance.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponseDTO registerUser(UserRegistrationRequestDTO requestDTO) {

        if (userRepository.existsByEmail(requestDTO.getEmail())) {
            // global exception handler remaining
            throw new IllegalArgumentException("Email is already in use");
        }

        // Map DTO to Entity
        User user = new User(
                requestDTO.getEmail(),
                passwordEncoder.encode(requestDTO.getPassword()),
                requestDTO.getRole()
        );

        // Save to database
        User savedUser = userRepository.save(user);

        // Map Entity back to Response DTO
        return new UserResponseDTO(savedUser);
    }
}