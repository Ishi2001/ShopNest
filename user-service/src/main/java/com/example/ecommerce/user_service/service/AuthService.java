package com.example.ecommerce.user_service.service;

import com.example.ecommerce.user_service.dto.LoginRequest;
import com.example.ecommerce.user_service.dto.LoginResponse;
import com.example.ecommerce.user_service.dto.RegisterRequest;
import com.example.ecommerce.user_service.dto.UserResponse;
import com.example.ecommerce.user_service.entity.Role;
import com.example.ecommerce.user_service.entity.User;
import com.example.ecommerce.user_service.exception.DuplicateEmailException;
import com.example.ecommerce.user_service.exception.InvalidCredentialsException;
import com.example.ecommerce.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;



    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException("Email already registered");
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.CUSTOMER);

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole()
        );
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new InvalidCredentialsException(
                        "Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException(
                    "Invalid email or password");
        }

        String token = jwtService.generateToken(user);

        return new LoginResponse(
                token,
                user.getId(),
                user.getRole().name()
        );
    }

}
