package com.example.demo.account;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.core.exception.AppException;
import com.example.demo.core.message.MessageConst;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class AccountService {

    private final AccountMapper accountMapper;
    private final PasswordEncoder passwordEncoder;
    private final PasswordHistoryMapper passwordHistoryMapper;
    private final TemporaryPasswordGenerator temporaryPasswordGenerator;

    private static final int PASSWORD_HISTRY_LIMIT = 3;

    @Transactional(readOnly = true)
    public List<Account> findAll() {
        return accountMapper.findAll();
    }

    @Transactional(readOnly = true)
    public Account getManagedAccount(String username) {
        Account account = accountMapper.findByUsername(username);
        if (account == null) {
            throw new AppException(MessageConst.ME404);
        }
        return account;
    }

    public String resetPassword(String username, Integer versionNo) {
        String temporaryPassword = temporaryPasswordGenerator.generate();

        Account account = new Account();
        account.setUsername(username);
        account.setPassword(passwordEncoder.encode(temporaryPassword));
        account.setVersionNo(versionNo);
        int i = accountMapper.resetPassword(account);
        if (i == 0) {
            throw new OptimisticLockingFailureException(MessageConst.ME901);
        }
        passwordHistoryMapper.insert(username, account.getPassword());
        passwordHistoryMapper.deleteOverLimit(username, PASSWORD_HISTRY_LIMIT);
        return temporaryPassword;
    }

    public void unlock(String username, Integer versionNo) {
        int i = accountMapper.unlock(username, versionNo);
        if (i == 0) {
            throw new OptimisticLockingFailureException(MessageConst.ME901);
        }
    }

    @Transactional(readOnly = true)
    public Account getByUsername(String username) {
        Account account = accountMapper.findByUsername(username);
        if (account == null) {
            throw new UsernameNotFoundException(username);
        }
        return account;
    }

    public void updatePassword(EditPasswordDto dto) {

        Account acount = accountMapper.findByUsername(dto.username());
        if (acount.isLocked()) {
            throw new AppException(MessageConst.ME902);
        }
        if (!passwordEncoder.matches(dto.password(), acount.getPassword())) {
            throw new AppException(MessageConst.ME905);
        }

        if (dto.password().equals(dto.newPassword())) {
            throw new AppException(MessageConst.ME906);
        }

        List<PasswordHistory> list = passwordHistoryMapper.findRecentByUsername(dto.username(),
                PASSWORD_HISTRY_LIMIT);
        for (PasswordHistory passwordHistory : list) {
            if (passwordEncoder.matches(dto.newPassword(), passwordHistory.getPassword())) {
                throw new AppException(MessageConst.ME904);
            }
        }

        Account acc = new Account();
        BeanUtils.copyProperties(dto, acc);
        acc.setPassword(passwordEncoder.encode(dto.newPassword()));
        int i = accountMapper.updatePassword(acc);
        if (i == 0) {
            throw new OptimisticLockingFailureException(MessageConst.ME901);
        }
        passwordHistoryMapper.insert(acc.getUsername(), acc.getPassword());
        passwordHistoryMapper.deleteOverLimit(acc.getUsername(), PASSWORD_HISTRY_LIMIT);
    }

    public LocalDateTime loginSuccess(String username) {
        LocalDateTime lastLoginAt = accountMapper.findByUsername(username).getLastLoginAt();
        accountMapper.updateLoginSuccess(username);
        return lastLoginAt;
    }

    public void loginFailure(String username) {
        Account account = accountMapper.findByUsername(username);
        if (account != null && !account.isLocked()) {
            if (account.getFailedCount() >= 2) {
                accountMapper.lockout(username);
            } else {
                accountMapper.updateFailedCount(username);
            }
        }
    }

    public void updateMfaEnabled(String username, String password, boolean enabled, Integer versionNo) {
        Account account = accountMapper.findByUsername(username);
        if (account.isLocked()) {
            throw new AppException(MessageConst.ME902);
        }
        if (!passwordEncoder.matches(password, account.getPassword())) {
            throw new AppException(MessageConst.ME905);
        }

        Account acc = new Account();
        acc.setUsername(username);
        acc.setMfaEnabled(enabled ? 1 : 0);
        acc.setVersionNo(versionNo);
        int i = accountMapper.updateMfaEnabled(acc);
        if (i == 0) {
            throw new OptimisticLockingFailureException(MessageConst.ME901);
        }
    }
}
