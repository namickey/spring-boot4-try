package com.example.demo.account;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.core.message.MessageConst;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class UnlockAccountController {

    private static final Logger logger = LoggerFactory.getLogger(UnlockAccountController.class);

    private final AccountService accountService;
    private final MessageSource messages;

    @PostMapping("/admin/users/{username}/unlock")
    public String unlock(@PathVariable String username, @Validated UnlockAccountForm form, BindingResult result,
            Authentication authentication, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "redirect:/admin/users";
        }
        accountService.getManagedAccount(username);

        try {
            accountService.unlock(username, form.versionNo());
        } catch (OptimisticLockingFailureException e) {
            redirectAttributes.addFlashAttribute("error",
                    messages.getMessage(e.getMessage(), null, Locale.getDefault()));
            return "redirect:/admin/users";
        }

        logger.info("account unlock: target={}, by={}", username, authentication.getName());
        redirectAttributes.addFlashAttribute("message",
                messages.getMessage(MessageConst.MI005, null, Locale.getDefault()));
        return "redirect:/admin/users";
    }
}
