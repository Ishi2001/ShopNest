package com.example.ecommerce.user_service.controller;

import com.example.ecommerce.user_service.entity.Role;
import com.example.ecommerce.user_service.entity.User;
import com.example.ecommerce.user_service.exception.UserNotFoundException;
import com.example.ecommerce.user_service.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = UserController.class, properties = {
        "spring.cloud.config.enabled=false",
        "spring.cloud.config.import-check.enabled=false",
        "spring.config.import=optional:configserver:"
})
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @Test
    void getCurrentUser_shouldReturnUser() throws Exception {
        Long userId = 7L;
        when(userRepository.findById(userId))
                .thenReturn(Optional.of(createUser(userId)));

        mockMvc.perform(get("/users/me")
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"));

        verify(userRepository).findById(userId);
    }

    @Test
    void getCurrentUser_shouldReturnNotFound_whenUserDoesNotExist() throws Exception {
        Long userId = 99L;
        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/users/me")
                        .header("X-User-Id", userId))
                .andExpect(status().isNotFound());

        verify(userRepository).findById(userId);
    }

    @Test
    void getCurrentUser_shouldReturnBadRequest_whenUserIdHeaderIsMissing() throws Exception {
        mockMvc.perform(get("/users/me"))
                .andExpect(status().isBadRequest());

        verify(userRepository, never()).findById(any());
    }

    private User createUser(Long id) {
        User user = new User();
        user.setId(id);
        user.setName("John Doe");
        user.setEmail("john@example.com");
        user.setPassword("encoded-password");
        user.setRole(Role.CUSTOMER);
        return user;
    }
}
