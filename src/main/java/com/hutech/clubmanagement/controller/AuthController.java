package com.hutech.clubmanagement.controller;

import com.hutech.clubmanagement.dto.RegisterForm;
import com.hutech.clubmanagement.entity.enums.Role;
import com.hutech.clubmanagement.security.CustomUserDetails;
import com.hutech.clubmanagement.service.BusinessException;
import com.hutech.clubmanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(@AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser != null) {
            return "redirect:/dashboard-redirect";
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model, @AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser != null) {
            return "redirect:/dashboard-redirect";
        }
        model.addAttribute("registerForm", new RegisterForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute("registerForm") RegisterForm form,
                                 BindingResult result,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "auth/register";
        }
        try {
            userService.registerStudent(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đăng ký tài khoản thành công! Vui lòng đăng nhập bằng Email hoặc MSSV.");
            return "redirect:/login";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/dashboard-redirect")
    public String redirectAfterLogin(@AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser == null) {
            return "redirect:/";
        }
        if (currentUser.getRole() == Role.ADMIN) {
            return "redirect:/admin/dashboard";
        }
        if (currentUser.getRole() == Role.CLUB_LEADER) {
            return "redirect:/leader/dashboard";
        }
        return "redirect:/student/dashboard";
    }

    @GetMapping("/403")
    public String accessDenied() {
        return "error/403";
    }
}
