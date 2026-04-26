package com.sis.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sis.dto.AuthRequest;
import com.sis.entity.User;
import com.sis.repository.UserRepository;
import com.sis.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    public void setUp() {
        // Clear existing users
        userRepository.deleteAll();
        
        // Create test user
        User testUser = new User();
        testUser.setEmail("test@example.com");
        testUser.setPassword(passwordEncoder.encode("password123"));
        testUser.setFullName("Test User");
        testUser.setRole(User.UserRole.STUDENT);
        userRepository.save(testUser);
    }

    @Test
    public void testSuccessfulLogin() throws Exception {
        AuthRequest loginRequest = new AuthRequest("test@example.com", "password123");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.fullName").value("Test User"))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andReturn();

        System.out.println("✅ testSuccessfulLogin PASSED");
        System.out.println("Response: " + result.getResponse().getContentAsString());
    }

    @Test
    public void testFailedLoginInvalidPassword() throws Exception {
        AuthRequest loginRequest = new AuthRequest("test@example.com", "wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));

        System.out.println("✅ testFailedLoginInvalidPassword PASSED");
    }

    @Test
    public void testFailedLoginUserNotFound() throws Exception {
        AuthRequest loginRequest = new AuthRequest("nonexistent@example.com", "password123");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));

        System.out.println("✅ testFailedLoginUserNotFound PASSED");
    }

    @Test
    public void testLoginWithEmptyEmail() throws Exception {
        AuthRequest loginRequest = new AuthRequest("", "password123");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());

        System.out.println("✅ testLoginWithEmptyEmail PASSED");
    }

    @Test
    public void testLoginWithEmptyPassword() throws Exception {
        AuthRequest loginRequest = new AuthRequest("test@example.com", "");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());

        System.out.println("✅ testLoginWithEmptyPassword PASSED");
    }

    @Test
    public void testTokenGeneration() throws Exception {
        AuthRequest loginRequest = new AuthRequest("test@example.com", "password123");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        String token = objectMapper.readTree(responseBody).get("token").asText();

        // Verify token is valid
        assert jwtTokenProvider.validateToken(token);
        assert jwtTokenProvider.getEmailFromToken(token).equals("test@example.com");

        System.out.println("✅ testTokenGeneration PASSED");
    }
}
