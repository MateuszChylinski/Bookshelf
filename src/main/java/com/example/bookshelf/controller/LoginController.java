package com.example.bookshelf.controller;

import com.example.bookshelf.model.entities.UserEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String createUserObject(Model model) {
        model.addAttribute("loginUser", new UserEntity());
        return "login";
    }
}
