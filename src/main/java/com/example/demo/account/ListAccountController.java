package com.example.demo.account;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ListAccountController {

    private final AccountService accountService;

    @GetMapping("/admin/users")
    public String list(Authentication authentication, Model model) {
        model.addAttribute("accounts", accountService.findAll());
        model.addAttribute("currentUsername", authentication.getName());
        return "account/list";
    }
}
