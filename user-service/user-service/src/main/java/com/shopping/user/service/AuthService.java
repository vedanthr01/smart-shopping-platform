package com.shopping.user.service;

import com.shopping.user.dto.*;
import com.shopping.user.model.Role;
import com.shopping.user.model.User;
import com.shopping.user.repository.UserRepository;
import com.shopping.user.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    public ApiResponse<AuthResponse> register(RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            return ApiResponse.error("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            return ApiResponse.error("Email already registered");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .address(request.getAddress())
                .role(request.getRole() != null &&
                        request.getRole().equals("ROLE_ADMIN")
                        ? Role.ROLE_ADMIN : Role.ROLE_CUSTOMER)
                .build();

        User saved = userRepository.save(user);

        UserDetails userDetails =
                userDetailsService.loadUserByUsername(saved.getUsername());
        String token = jwtUtil.generateToken(userDetails);

        return ApiResponse.success("Registration successful",
                AuthResponse.builder()
                        .token(token)
                        .userId(saved.getId())
                        .username(saved.getUsername())
                        .email(saved.getEmail())
                        .role(saved.getRole().name())
                        .build());
    }

    public ApiResponse<AuthResponse> login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(), request.getPassword()));
        } catch (BadCredentialsException e) {
            return ApiResponse.error("Invalid username or password");
        }

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow();

        UserDetails userDetails =
                userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtUtil.generateToken(userDetails);

        return ApiResponse.success("Login successful",
                AuthResponse.builder()
                        .token(token)
                        .userId(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .role(user.getRole().name())
                        .build());
    }

    public ApiResponse<UserProfileDTO> getProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ApiResponse.success("Profile fetched",
                UserProfileDTO.fromEntity(user));
    }
}