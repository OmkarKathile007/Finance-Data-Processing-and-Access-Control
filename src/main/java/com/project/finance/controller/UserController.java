package com.project.finance.controller;



import com.project.finance.dto.AuthResponseDTO;
import com.project.finance.dto.LoginRequestDTO;
import com.project.finance.dto.UserRegistrationRequestDTO;
import com.project.finance.dto.UserResponseDTO;
import com.project.finance.security.CustomUserDetails;
import com.project.finance.security.JwtUtils;
import com.project.finance.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public UserController(UserService userService,AuthenticationManager authenticationManager, JwtUtils jwtUtils) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> registerUser(@Valid @RequestBody UserRegistrationRequestDTO requestDTO) {
        UserResponseDTO responseDTO = userService.registerUser(requestDTO);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED); // 201
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> loginUser(@Valid @RequestBody LoginRequestDTO requestDTO) {
        // automatically check the database and throw an exception if credentials are wrong
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(requestDTO.getEmail(), requestDTO.getPassword())
        );

        // we get here, credentials are correct. Generate the token.
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtUtils.generateToken(userDetails);

        AuthResponseDTO response = new AuthResponseDTO(
                token,
                userDetails.getUsername(),
                userDetails.getUser().getRole()
        );

        return ResponseEntity.ok(response);
    }
}
