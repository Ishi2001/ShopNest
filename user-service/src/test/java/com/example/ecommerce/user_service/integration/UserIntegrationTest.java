package com.example.ecommerce.user_service.integration;

import com.example.ecommerce.user_service.entity.Role;
import com.example.ecommerce.user_service.entity.User;
import com.example.ecommerce.user_service.repository.AddressRepository;
import com.example.ecommerce.user_service.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@TestPropertySource(properties = {
        "spring.config.import=optional:configserver:",
        "spring.cloud.config.enabled=false",
        "spring.cloud.config.import-check.enabled=false",
        "eureka.client.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:user-integration-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never",
        "jwt.secretKey=test-only-secret-key-with-at-least-32-characters",
        "jwt.expiration=3600000"
})
class UserIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AddressRepository addressRepository;

    @BeforeEach
    void cleanDatabase() {
        addressRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void register_shouldCreateUserInDatabase() throws Exception {
        String email = "integration@example.com";

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("John Doe", email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("CUSTOMER"));

        User savedUser = userRepository.findByEmail(email).orElseThrow();

        assertEquals("John Doe", savedUser.getName());
        assertEquals(email, savedUser.getEmail());
        assertEquals(Role.CUSTOMER, savedUser.getRole());
        assertNotEquals("password123", savedUser.getPassword());
    }

    @Test
    void login_shouldReturnAccessToken_forRegisteredUser() throws Exception {
        String email = "login-integration@example.com";
        User registeredUser = registerUser("Login User", email);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.userId").value(registeredUser.getId()))
                .andExpect(jsonPath("$.role").value("CUSTOMER"));
    }

    @Test
    void getCurrentUser_shouldReturnUserFromDatabase() throws Exception {
        String email = "current-user@example.com";
        User registeredUser = registerUser("Current User", email);

        mockMvc.perform(get("/users/me")
                        .header("X-User-Id", registeredUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(registeredUser.getId()))
                .andExpect(jsonPath("$.name").value("Current User"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("CUSTOMER"));
    }

    @Test
    void createAddress_shouldSaveAddressForUser() throws Exception {
        User user = registerUser("Address User", "address@example.com");

        mockMvc.perform(post("/users/me/addresses")
                        .header("X-User-Id", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addressJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("John Doe"))
                .andExpect(jsonPath("$.city").value("Delhi"))
                .andExpect(jsonPath("$.defaultAddress").value(true));

        var savedAddress = addressRepository.findByUserId(user.getId())
                .stream()
                .findFirst()
                .orElseThrow();

        assertEquals(user.getId(), savedAddress.getUserId());
        assertEquals("John Doe", savedAddress.getFullName());
        assertEquals("Delhi", savedAddress.getCity());
        assertEquals("India", savedAddress.getCountry());
    }

    @Test
    void getAddresses_shouldReturnUserAddresses() throws Exception {
        User user = registerUser("Address List User", "address-list@example.com");
        createAddress(user.getId());

        mockMvc.perform(get("/users/me/addresses")
                        .header("X-User-Id", user.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("John Doe"))
                .andExpect(jsonPath("$[0].city").value("Delhi"))
                .andExpect(jsonPath("$[0].country").value("India"));
    }

    @Test
    void getAddress_shouldReturnAddressFromDatabase() throws Exception {
        User user = registerUser("Single Address User", "single-address@example.com");
        Long addressId = createAddress(user.getId());

        mockMvc.perform(get("/users/me/addresses/" + addressId)
                        .header("X-User-Id", user.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(addressId))
                .andExpect(jsonPath("$.fullName").value("John Doe"))
                .andExpect(jsonPath("$.city").value("Delhi"));
    }

    @Test
    void updateAddress_shouldUpdateAddressInDatabase() throws Exception {
        User user = registerUser("Update Address User", "update-address@example.com");
        Long addressId = createAddress(user.getId());

        mockMvc.perform(put("/users/me/addresses/" + addressId)
                        .header("X-User-Id", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedAddressJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(addressId))
                .andExpect(jsonPath("$.line1").value("Updated Street"))
                .andExpect(jsonPath("$.city").value("Mumbai"))
                .andExpect(jsonPath("$.defaultAddress").value(false));

        var updatedAddress = addressRepository.findByIdAndUserId(addressId, user.getId())
                .orElseThrow();

        assertEquals("Updated Street", updatedAddress.getLine1());
        assertEquals("Mumbai", updatedAddress.getCity());
        assertTrue(!updatedAddress.isDefaultAddress());
    }

    @Test
    void deleteAddress_shouldDeleteAddressFromDatabase() throws Exception {
        User user = registerUser("Delete Address User", "delete-address@example.com");
        Long addressId = createAddress(user.getId());

        mockMvc.perform(delete("/users/me/addresses/" + addressId)
                        .header("X-User-Id", user.getId()))
                .andExpect(status().isNoContent());

        assertTrue(addressRepository.findById(addressId).isEmpty());
    }

    @Test
    void getAddress_shouldReturnNotFound_whenAddressDoesNotExist() throws Exception {
        User user = registerUser("Missing Address User", "missing-address@example.com");

        mockMvc.perform(get("/users/me/addresses/999999")
                        .header("X-User-Id", user.getId()))
                .andExpect(status().isNotFound());
    }

    private User registerUser(String name, String email) throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson(name, email)))
                .andExpect(status().isOk());

        return userRepository.findByEmail(email).orElseThrow();
    }

    private Long createAddress(Long userId) throws Exception {
        mockMvc.perform(post("/users/me/addresses")
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addressJson()))
                .andExpect(status().isOk());

        return addressRepository.findByUserId(userId)
                .stream()
                .findFirst()
                .orElseThrow()
                .getId();
    }

    private String registerJson(String name, String email) {
        return """
                {
                  "name": "%s",
                  "email": "%s",
                  "password": "password123"
                }
                """.formatted(name, email);
    }

    private String loginJson(String email) {
        return """
                {
                  "email": "%s",
                  "password": "password123"
                }
                """.formatted(email);
    }

    private String addressJson() {
        return """
                {"fullName":"John Doe","phone":"9876543210","line1":"Main Street",
                 "line2":"Apartment 2A","city":"Delhi","state":"Delhi",
                 "postalCode":"110001","country":"India","defaultAddress":true}
                """;
    }

    private String updatedAddressJson() {
        return """
                {"fullName":"John Doe Updated","phone":"9876543211","line1":"Updated Street",
                 "line2":"Apartment 5C","city":"Mumbai","state":"Maharashtra",
                 "postalCode":"400001","country":"India","defaultAddress":false}
                """;
    }
}
