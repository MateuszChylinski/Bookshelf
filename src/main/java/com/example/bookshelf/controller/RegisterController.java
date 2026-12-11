package com.example.bookshelf.controller;

import com.example.bookshelf.exception.VerificationException;
import com.example.bookshelf.model.form.UserForm;
import com.example.bookshelf.service.database.UserDatabaseService;
import com.example.bookshelf.service.rest.verification.EmailVerification;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@AllArgsConstructor
public class RegisterController {

    private final UserDatabaseService userDatabaseService;
    private final EmailVerification emailVerification;

    @GetMapping("/register")
    public String createUserObject(Model model) {
        model.addAttribute("registerUser", new UserForm());
        return "register";
    }

    @PostMapping("/register")
    public String createNewAccount(
            @Valid @ModelAttribute UserForm userForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "error";
        }
        userDatabaseService.registerNewAccount(userForm);
        redirectAttributes.addFlashAttribute("registerMessage", "Account created. In order to use it, verify your email.");
        return "redirect:/login";
    }

    @GetMapping("/verify")
    public String verifyEmail(@RequestParam("token") String token,
                              RedirectAttributes redirectAttributes) {

        try {
            redirectAttributes.addFlashAttribute("verifyEmail", emailVerification.handleVerification(token));
        } catch (VerificationException e) {
            redirectAttributes.addFlashAttribute("exceptionVerifyEmail", e.getMessage());
        }

        return "redirect:/login";
    }
}


