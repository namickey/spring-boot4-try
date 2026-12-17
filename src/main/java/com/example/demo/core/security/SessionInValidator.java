package com.example.demo.core.security;

import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SessionInValidator {

    private final SessionRegistry sessionRegistry;

    public void expireOtherSessions(Object principal, String currentSessionId) {
        sessionRegistry.getAllSessions(principal, false)
                .stream().filter(information -> !information.getSessionId().equals(currentSessionId))
                .forEach(SessionInformation::expireNow);
    }

    public void expireAllSessions(String username) {
        sessionRegistry.getAllPrincipals().stream()
                .filter(principal -> principal instanceof UserDetails user && user.getUsername().equals(username))
                .flatMap(principal -> sessionRegistry.getAllSessions(principal, false).stream())
                .forEach(SessionInformation::expireNow);
    }
}
