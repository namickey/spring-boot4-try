package com.example.demo.account.mfa;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.example.demo.account.AccountService;
import com.example.demo.core.message.MessageConst;
import com.example.demo.core.security.LoginSuccessHandler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class VerifyMfaLoginController {

    private final AccountService accountService;
    private final LoginCodeService loginCodeService;
    private final LoginSuccessHandler loginSuccessHandler;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    @GetMapping("/login/verify")
    public String verifyForm(
            @SessionAttribute(name = LoginSuccessHandler.PENDING_MFA, required = false) Authentication pending,
            Model model) {
        if (pending == null) {
            return "redirect:/login";
        }
        model.addAttribute("verifyMfaLoginForm", new VerifyMfaLoginForm(null));
        return "account/login-mfa-verify";
    }

    @PostMapping("/login/verify")
    public String verify(@Validated VerifyMfaLoginForm form, BindingResult result,
            @SessionAttribute(name = LoginSuccessHandler.PENDING_MFA, required = false) Authentication pending,
            HttpServletRequest request, HttpServletResponse response) {

        if (pending == null) {
            return "redirect:/login";
        }
        if (accountService.getByUsername(pending.getName()).isLocked()) {
            request.getSession().invalidate();
            return "redirect:/login?locked";
        }
        if (result.hasErrors()) {
            return "account/login-mfa-verify";
        }
        if (!loginCodeService.consume(pending.getName(), form.code())) {
            accountService.loginFailure(pending.getName());
            if (accountService.getByUsername(pending.getName()).isLocked()) {
                request.getSession().invalidate();
                return "redirect:/login?locked";
            }
            result.reject(MessageConst.ME909);
            return "account/login-mfa-verify";
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(pending);
        SecurityContextHolder.setContext(context);
        request.changeSessionId();
        securityContextRepository.saveContext(context, request, response);
        request.getSession().removeAttribute(LoginSuccessHandler.PENDING_MFA);
        loginSuccessHandler.recordLogin(request, pending.getName());
        return "redirect:/";
    }

}
