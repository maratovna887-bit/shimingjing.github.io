package com.example.onlinequiz.controller;

import com.example.onlinequiz.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserController {
    public record Registration(
            @NotBlank(message = "Атыңызды енгізіңіз.")
            @Size(max = 100, message = "Аты 100 таңбадан аспауы керек.") String username,
            @NotBlank(message = "Электрондық поштаңызды енгізіңіз.")
            @Email(message = "Электрондық пошта пішімі дұрыс емес.")
            @Size(max = 150, message = "Пошта 150 таңбадан аспауы керек.") String email,
            String password) {}

    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("registration", new Registration("", "", ""));
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute Registration registration, BindingResult errors) {
        if (!UserService.validPassword(registration.password())) {
            errors.rejectValue("password", "password.invalid", "Құпиясөз кемінде 8 таңба, ең көбі 72 байт болуы керек.");
        }
        if (errors.hasErrors()) {
            return "register";
        }
        if (!users.register(registration.username(), registration.email(), registration.password())) {
            errors.rejectValue("email", "email.duplicate", "Бұл электрондық пошта тіркелген.");
            return "register";
        }
        return "redirect:/login?registered";
    }
}
