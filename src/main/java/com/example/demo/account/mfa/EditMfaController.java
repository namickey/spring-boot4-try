package com.example.demo.account.mfa;

import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.account.Account;
import com.example.demo.account.AccountService;
import com.example.demo.core.exception.AppException;
import com.example.demo.core.message.MessageConst;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class EditMfaController {

    private final AccountService accountService;
    private final MessageSource messages;

    @GetMapping("/account/mfa/edit")
    public String editForm(Authentication authentication, Model model) {
        Account account = accountService.getByUsername(authentication.getName());
        EditMfaForm form = new EditMfaForm(account.getMfaEnabled() == 1, null, account.getVersionNo());
        model.addAttribute("editMfaForm", form);
        return "account/mfa-edit";
    }

    @PostMapping("/account/mfa/edit")
    public String edit(@Validated EditMfaForm form, BindingResult result, Authentication authentication,
            RedirectAttributes redirectAttributes, HttpServletRequest request) throws ServletException {

        if (result.hasErrors()) {
            return "account/mfa-edit";
        }

        try {
            accountService.updateMfaEnabled(authentication.getName(), form.password(), form.enabled(),
                    form.versionNo());
        } catch (OptimisticLockingFailureException e) {
            result.reject(e.getMessage());
            return "account/mfa-edit";
        } catch (AppException e) {
            if (MessageConst.ME905.equals(e.getMessageId())) {
                accountService.loginFailure(authentication.getName());
                if (accountService.getByUsername(authentication.getName()).isLocked()) {
                    request.logout();
                    return "redirect:/login?locked";
                }
            }
            result.reject(e.getMessage());
            return "account/mfa-edit";
        }
        redirectAttributes.addFlashAttribute("message",
                messages.getMessage(MessageConst.MI006, null, Locale.getDefault()));
        return "redirect:/";
    }
}
