package com.example.demo.core.security;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;

import com.example.demo.account.AccountService;
import com.example.demo.account.mfa.LoginCodeService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    public static final String PENDING_MFA = "pendingMfaAuthentication";
    private final AccountService accountService;
    private final LoginCodeService loginCodeService;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException {

        if (accountService.getByUsername(authentication.getName()).getMfaEnabled() == 1) {
            SecurityContextHolder.clearContext();
            securityContextRepository.saveContext(SecurityContextHolder.createEmptyContext(), request, response);
            loginCodeService.issue(authentication.getName());
            request.getSession().setAttribute(PENDING_MFA, authentication);
            response.sendRedirect(request.getContextPath() + "/login/verify");
            return;
        }

        recordLogin(request, authentication.getName());
        response.sendRedirect(request.getContextPath() + "/");
    }

    public void recordLogin(HttpServletRequest request, String username) {
        LocalDateTime lastLoginAt = accountService.loginSuccess(username);
        request.getSession().setAttribute("lastLoginAt", lastLoginAt);
    }
}
