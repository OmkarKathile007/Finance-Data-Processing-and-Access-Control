package com.project.finance.service.impl;



import com.project.finance.dto.UserRegistrationRequestDTO;
import com.project.finance.dto.UserResponseDTO;
import com.project.finance.model.User;
import com.project.finance.repository.UserRepository;
import com.project.finance.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
import com.project.finance.model.Role;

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

            throw new IllegalArgumentException("Email is already in use");
        }

        // Map DTO to Entity
        User user = new User(
                requestDTO.getEmail(),
                passwordEncoder.encode(requestDTO.getPassword()),
                requestDTO.getRole()
        );


        User savedUser = userRepository.save(user);


        return new UserResponseDTO(savedUser);
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponseDTO updateUserRole(Long userId, Role newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        user.setRole(newRole);
        User savedUser = userRepository.save(user);
        return new UserResponseDTO(savedUser);
    }

    @Override
    public UserResponseDTO updateUserStatus(Long userId, boolean isActive) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        user.setActive(isActive);
        User savedUser = userRepository.save(user);
        return new UserResponseDTO(savedUser);
    }


}