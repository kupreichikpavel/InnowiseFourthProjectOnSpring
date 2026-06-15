package com.example.innowisefourthprojectonspring.controller;

import com.example.innowisefourthprojectonspring.dto.RegisterRequest;
import com.example.innowisefourthprojectonspring.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerRequest") RegisterRequest registerRequest,
                           BindingResult bindingResult) {

        if (userService.existsByLogin(registerRequest.getLogin())) {
            bindingResult.rejectValue("login", "error.login", "Пользователь с таким логином уже существует");
        }

        if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.confirmPassword", "Пароли не совпадают");
        }

        if (bindingResult.hasErrors()) {
            return "register";
        }

        userService.register(registerRequest);
        return "redirect:/login?registered";
    }
}