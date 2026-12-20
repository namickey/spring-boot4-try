package com.example.demo.account;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.core.exception.AppException;
import com.example.demo.core.message.MessageConst;
import com.example.demo.core.security.SessionInValidator;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ResetPasswordController {

    private static final Logger logger = LoggerFactory.getLogger(ResetPasswordController.class);

    private final AccountService accountService;
    private final MessageSource messages;
    private final SessionInValidator sessionInValidator;

    @GetMapping("/admin/users/{username}/password-reset")
    public String confirm(@PathVariable String username, Authentication authentication, Model model) {
        rejectOwnAccount(username, authentication);
        model.addAttribute("account", accountService.getManagedAccount(username));
        return "account/password-reset";
    }

    @PostMapping("/admin/users/{username}/password-reset")
    public String reset(@PathVariable String username, @Validated ResetPasswordForm form, BindingResult result,
            Authentication authentication, Model model, RedirectAttributes redirectAttributes) {
        rejectOwnAccount(username, authentication);
        if (result.hasErrors()) {
            return "redirect:/admin/users";
        }
        accountService.getManagedAccount(username);

        String temporaryPassword;
        try {
            temporaryPassword = accountService.resetPassword(username, form.versionNo());
        } catch (OptimisticLockingFailureException e) {
            redirectAttributes.addFlashAttribute("error",
                    messages.getMessage(e.getMessage(), null, Locale.getDefault()));
            return "redirect:/admin/users";
        }

        sessionInValidator.expireAllSessions(username);
        logger.info("password reset: target={}, by={}", username, authentication.getName());

        model.addAttribute("username", username);
        model.addAttribute("temporaryPassword", temporaryPassword);
        return "account/password-reset-complete";
    }

    private void rejectOwnAccount(String username, Authentication authentication) {
        if (username.equals(authentication.getName())) {
            throw new AppException(MessageConst.ME908);
        }
    }
}
