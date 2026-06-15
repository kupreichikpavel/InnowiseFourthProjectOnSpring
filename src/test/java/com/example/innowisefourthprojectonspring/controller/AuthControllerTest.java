package com.example.innowisefourthprojectonspring.controller;

import com.example.innowisefourthprojectonspring.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void showLoginPageShouldReturnLoginView() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void showRegisterPageShouldReturnRegisterView() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("registerRequest"));
    }

    @Test
    void registerShouldRedirectToLoginWhenDataIsValid() throws Exception {
        when(userService.existsByLogin("new_user")).thenReturn(false);

        mockMvc.perform(post("/register")
                        .param("login", "new_user")
                        .param("name", "New User")
                        .param("password", "password")
                        .param("confirmPassword", "password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        verify(userService).existsByLogin("new_user");
        verify(userService).register(any());
    }

    @Test
    void registerShouldReturnRegisterViewWhenLoginAlreadyExists() throws Exception {
        when(userService.existsByLogin("user")).thenReturn(true);

        mockMvc.perform(post("/register")
                        .param("login", "user")
                        .param("name", "User")
                        .param("password", "password")
                        .param("confirmPassword", "password"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("registerRequest", "login"));

        verify(userService).existsByLogin("user");
        verify(userService, never()).register(any());
    }

    @Test
    void registerShouldReturnRegisterViewWhenPasswordsDoNotMatch() throws Exception {
        when(userService.existsByLogin("new_user")).thenReturn(false);

        mockMvc.perform(post("/register")
                        .param("login", "new_user")
                        .param("name", "New User")
                        .param("password", "password")
                        .param("confirmPassword", "another-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("registerRequest", "confirmPassword"));

        verify(userService).existsByLogin("new_user");
        verify(userService, never()).register(any());
    }

    @Test
    void registerShouldReturnRegisterViewWhenValidationFails() throws Exception {
        mockMvc.perform(post("/register")
                        .param("login", "")
                        .param("name", "")
                        .param("password", "")
                        .param("confirmPassword", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors(
                        "registerRequest",
                        "login",
                        "name",
                        "password",
                        "confirmPassword"
                ));

        verify(userService, never()).register(any());
    }
}