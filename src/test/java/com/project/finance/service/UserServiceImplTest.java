//package com.project.finance.service;
//
//import com.project.finance.dto.UserResponseDTO;
//import com.project.finance.model.Role;
//import com.project.finance.model.User;
//import com.project.finance.repository.UserRepository;
//import com.project.finance.service.impl.UserServiceImpl;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.security.crypto.password.PasswordEncoder;
//
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class UserServiceImplTest {
//
//    @Mock
//    private UserRepository userRepository;
//
//    @Mock
//    private PasswordEncoder passwordEncoder;
//
//    @InjectMocks
//    private UserServiceImpl userService;
//
//    private User testUser;
//
//    @BeforeEach
//    void setUp() {
//        testUser = new User("test@example.com", "hashedpassword", Role.VIEWER);
//        // Reflection or setter would normally be used here if ID is needed,
//        // but for this test, an entity without an ID is fine.
//    }
//
//    @Test
//    void updateUserRole_Success() {
//        // Arrange: Tell the fake repository what to return when asked
//        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
//        when(userRepository.save(any(User.class))).thenReturn(testUser);
//
//        // Act: Call the real service method
//        UserResponseDTO response = userService.updateUserRole(1L, Role.ANALYST);
//
//        // Assert: Verify the role was changed and saved
//        assertEquals(Role.ANALYST, response.getRole());
//        verify(userRepository, times(1)).save(testUser);
//    }
//
//    @Test
//    void updateUserRole_UserNotFound_ThrowsException() {
//        // Arrange: Repository returns empty
//        when(userRepository.findById(99L)).thenReturn(Optional.empty());
//
//        // Act & Assert: Verify it throws the correct exception
//        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//            userService.updateUserRole(99L, Role.ANALYST);
//        });
//
//        assertEquals("User not found with id: 99", exception.getMessage());
//        // Verify save was NEVER called because it crashed first
//        verify(userRepository, never()).save(any(User.class));
//    }
//}

package com.project.finance.service;

import com.project.finance.dto.UserRegistrationRequestDTO;
import com.project.finance.dto.UserResponseDTO;
import com.project.finance.model.Role;
import com.project.finance.model.User;
import com.project.finance.repository.UserRepository;
import com.project.finance.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("test@example.com", "hashedpassword", Role.VIEWER);
    }

    //  registerUser

    @Test
    void registerUser_Success() {
        // Arrange
        UserRegistrationRequestDTO dto =
                new UserRegistrationRequestDTO("new@example.com", "password123", Role.ANALYST);

        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed123");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        UserResponseDTO response = userService.registerUser(dto);

        // Assert
        assertEquals("new@example.com", response.getEmail());
        assertEquals(Role.ANALYST, response.getRole());
        assertTrue(response.isActive());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void registerUser_DuplicateEmail_ThrowsException() {
        // Arrange
        UserRegistrationRequestDTO dto =
                new UserRegistrationRequestDTO("test@example.com", "password123", Role.VIEWER);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(dto));

        assertEquals("Email is already in use", ex.getMessage());
        // save should never be called if email already exists
        verify(userRepository, never()).save(any(User.class));
    }

    //

    @Test
    void getAllUsers_ReturnsAllUsers() {
        // Arrange
        User user2 = new User("admin@example.com", "hashed", Role.ADMIN);
        when(userRepository.findAll()).thenReturn(List.of(testUser, user2));

        // Act
        List<UserResponseDTO> result = userService.getAllUsers();

        // Assert
        assertEquals(2, result.size());
        verify(userRepository, times(1)).findAll();
    }

    // updateUserRole

    @Test
    void updateUserRole_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        UserResponseDTO response = userService.updateUserRole(1L, Role.ANALYST);

        assertEquals(Role.ANALYST, response.getRole());
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void updateUserRole_UserNotFound_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.updateUserRole(99L, Role.ANALYST));

        assertEquals("User not found with id: 99", ex.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    // updateUserStatus

    @Test
    void updateUserStatus_Deactivate_Success() {
        // Arrange: user is currently active
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act: deactivate them
        UserResponseDTO response = userService.updateUserStatus(1L, false);

        // Assert: isActive should now be false
        assertFalse(response.isActive());
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void updateUserStatus_UserNotFound_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.updateUserStatus(99L, false));

        assertEquals("User not found with id: 99", ex.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }
}