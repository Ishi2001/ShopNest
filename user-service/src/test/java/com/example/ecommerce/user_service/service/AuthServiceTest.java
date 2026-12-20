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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {


    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;



    @Test
    void register_shouldCreateCustomer_whenEmailIsAvailable() {
        RegisterRequest request = new RegisterRequest(
                "John Doe",
                "john@example.com",
                "password123"
        );
        when(userRepository.existsByEmail(request.email()))
                .thenReturn(false);

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setName("John Doe");
        savedUser.setEmail("john@example.com");
        savedUser.setPassword("encodedPassword");
        savedUser.setRole(Role.CUSTOMER);

        when(passwordEncoder.encode(request.password()))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        UserResponse response = authService.register(request);

        assertEquals(1L, response.id());
        assertEquals("John Doe", response.name());
        assertEquals("john@example.com", response.email());
        assertEquals(Role.CUSTOMER, response.role());

        verify(userRepository).existsByEmail("john@example.com");
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));

    }

    @Test
    void register_shouldThrowException_whenEmailAlreadyExists(){
        RegisterRequest request = new RegisterRequest(
                "John Doe",
                "john@example.com",
                "password123"
        );
        when(userRepository.existsByEmail(request.email()))
                .thenReturn(true);

        assertThrows(
                DuplicateEmailException.class,
                () -> authService.register(request)
        );

        verify(userRepository).existsByEmail("john@example.com");
    }

    @Test
   void login_shouldReturnToken_whenCredentialsAreValid(){
        LoginRequest request = new LoginRequest(
                "john@example.com",
                "password123"
        );

        User user = new User();
        user.setId(1L);
        user.setName("John Doe");
        user.setEmail("john@example.com");
        user.setPassword("encodedPassword");
        user.setRole(Role.CUSTOMER);

        when(userRepository.findByEmail(request.email()))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )).thenReturn(true);

        when(jwtService.generateToken(user))
                .thenReturn("fake-jwt-token");

        LoginResponse response = authService.login(request);

        assertEquals("fake-jwt-token", response.accessToken());
        assertEquals(1L, response.userId());
        assertEquals("CUSTOMER", response.role());

        verify(userRepository).findByEmail("john@example.com");
        verify(passwordEncoder).matches(
                "password123",
                "encodedPassword"
        );
        verify(jwtService).generateToken(user);

    }
    @Test
   void login_shouldThrowException_whenEmailDoesNotExist(){
        LoginRequest request = new LoginRequest(
                "john@example.com",
                "password123"
        );
        when(userRepository.findByEmail(request.email()))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(request)
        );
        verify(userRepository).findByEmail("john@example.com");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtService, never()).generateToken(any(User.class));

    }
   @Test
   void login_shouldThrowException_whenPasswordIsIncorrect(){
       LoginRequest request = new LoginRequest(
               "john@example.com",
               "wrongPassword123"
       );

       User user = new User();
       user.setId(1L);
       user.setName("John Doe");
       user.setEmail("john@example.com");
       user.setPassword("encodedPassword");
       user.setRole(Role.CUSTOMER);

       when(userRepository.findByEmail(request.email()))
               .thenReturn(Optional.of(user));

       when(passwordEncoder.matches(
               request.password(),
               user.getPassword()
       )).thenReturn(false);

       assertThrows(
               InvalidCredentialsException.class,
               () -> authService.login(request)
       );

       verify(userRepository).findByEmail("john@example.com");
       verify(passwordEncoder).matches(
               "wrongPassword123",
               "encodedPassword"
       );
       verify(jwtService, never()).generateToken(any(User.class));

   }

}
