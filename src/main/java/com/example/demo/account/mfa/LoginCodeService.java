package com.example.demo.account.mfa;

import java.security.SecureRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class LoginCodeService {

    private static final Logger logger = LoggerFactory.getLogger(LoginCodeService.class);

    private final LoginCodeMapper loginCodeMapper;
    private final SecureRandom random = new SecureRandom();

    @Value("${app.mfa.log-code:false}")
    private boolean logCode;

    public void issue(String username) {

        String code = "%06d".formatted(random.nextInt(1_000_000));
        loginCodeMapper.delete(username);
        loginCodeMapper.insert(username, code);
        if (logCode) {
            logger.info("login code: username={}, code={}", username, code);
        }
    }

    public boolean consume(String username, String code) {
        return loginCodeMapper.consume(username, code) == 1;
    }
}
