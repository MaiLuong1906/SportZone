package com.sportzone.controller;

import com.sportzone.model.User;
import com.sportzone.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterForm form,
                           BindingResult result,
                           RedirectAttributes redirectAttributes,
                           Model model) {

        if (!form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "error.confirmPassword",
                    "Mật khẩu xác nhận không khớp");
        }

        if (userService.existsByEmail(form.getEmail())) {
            result.rejectValue("email", "error.email", "Email đã được sử dụng");
        }

        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            userService.register(form.getFullName(), form.getEmail(),
                    form.getPassword(), form.getPhone());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đăng ký thành công! Vui lòng đăng nhập.");
            return "redirect:/auth/login";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Đăng ký thất bại: " + e.getMessage());
            return "auth/register";
        }
    }

    // ===== Inner DTO =====

    @lombok.Data
    public static class RegisterForm {
        @jakarta.validation.constraints.NotBlank(message = "Họ tên không được để trống")
        private String fullName;

        @jakarta.validation.constraints.Email(message = "Email không hợp lệ")
        @jakarta.validation.constraints.NotBlank(message = "Email không được để trống")
        private String email;

        @jakarta.validation.constraints.Size(min = 8, message = "Mật khẩu tối thiểu 8 ký tự")
        private String password;

        private String confirmPassword;

        private String phone;
    }
}
