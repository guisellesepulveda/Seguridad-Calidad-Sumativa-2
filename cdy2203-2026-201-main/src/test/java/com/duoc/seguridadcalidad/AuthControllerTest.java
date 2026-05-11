package com.duoc.seguridadcalidad;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import jakarta.servlet.http.HttpServletRequest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BackendService backendService;

    @MockitoBean
    private JwtCookieService jwtCookieService;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testLoginSuccess() throws Exception {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setUsername("testuser");
        authRequest.setPassword("password");

        AuthResponse authResponse = new AuthResponse("fake-jwt-token");

        when(backendService.login(any(AuthRequest.class))).thenReturn(authResponse);

        ResponseCookie mockCookie = ResponseCookie.from("token", "fake-jwt-token").build();
        when(jwtCookieService.createAuthCookie("fake-jwt-token")).thenReturn(mockCookie);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isNoContent())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, mockCookie.toString()));
    }

    @Test
    void testLoginUnauthorized() throws Exception {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setUsername("testuser");
        authRequest.setPassword("wrong");

        when(backendService.login(any(AuthRequest.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.UNAUTHORIZED, "Unauthorized"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testLoginBackendDown() throws Exception {
        AuthRequest authRequest = new AuthRequest();
        when(backendService.login(any(AuthRequest.class)))
                .thenThrow(new ResourceAccessException("Backend is down"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void testLogout() throws Exception {
        ResponseCookie clearCookie = ResponseCookie.from("token", "").maxAge(0).build();
        when(jwtCookieService.clearAuthCookie()).thenReturn(clearCookie);

        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testSessionHasToken() throws Exception {
        when(jwtCookieService.extractToken(any(HttpServletRequest.class))).thenReturn("some-token");

        mockMvc.perform(get("/api/auth/session"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testSessionNoToken() throws Exception {
        when(jwtCookieService.extractToken(any(HttpServletRequest.class))).thenReturn(null);

        mockMvc.perform(get("/api/auth/session"))
                .andExpect(status().isUnauthorized());
    }
}
