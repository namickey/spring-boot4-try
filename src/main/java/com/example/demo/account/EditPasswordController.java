package com.example.demo.account;

import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.core.exception.AppException;
import com.example.demo.core.message.MessageConst;
import com.example.demo.core.security.SessionInValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class EditPasswordController {

    private final AccountService accountService;
    private final MessageSource messages;
    private final SessionInValidator sessionInValidator;

    @ModelAttribute("passwordInit")
    public boolean passwordInit(Authentication authentication) {
        return accountService.getByUsername(authentication.getName()).getPasswordInit() == 1;
    }

    @GetMapping("/account/password/edit")
    public String editForm(Authentication authentication, Model model) {
        Account account = accountService.getByUsername(authentication.getName());
        EditPasswordForm form = new EditPasswordForm(null, null, null, account.getVersionNo());
        model.addAttribute("editPasswordForm", form);
        return "account/password-edit";
    }

    @PostMapping("/account/password/edit")
    public String edit(@Validated EditPasswordForm form, BindingResult result, Authentication authentication,
            RedirectAttributes redirectAttributes, HttpSession httpSession, HttpServletRequest request) throws ServletException {
        if (result.hasErrors()) {
            return "account/password-edit";
        }

        try {
            EditPasswordDto dto = form.toEditPasswordDto(authentication.getName());
            accountService.updatePassword(dto);
        } catch (OptimisticLockingFailureException e) {
            result.reject(e.getMessage());
            return "account/password-edit";
        } catch (AppException e) {
            if (MessageConst.ME905.equals(e.getMessageId())) {
                accountService.loginFailure(authentication.getName());
                if (accountService.getByUsername(authentication.getName()).isLocked()) {
                    request.logout();
                    return "redirect:/login?locked";
                }
            }
            result.reject(e.getMessage());
            return "account/password-edit";
        }

        sessionInValidator.expireOtherSessions(authentication.getPrincipal(), httpSession.getId());

        redirectAttributes.addFlashAttribute("message",
                messages.getMessage(MessageConst.MI004, null, Locale.getDefault()));
        return "redirect:/";
    }
}
