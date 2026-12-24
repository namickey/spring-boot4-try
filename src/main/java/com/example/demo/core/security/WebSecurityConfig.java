package com.example.demo.core.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
public class WebSecurityConfig {

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder(11);
        }

        @Bean
        public SessionRegistry sessionRegistry() {
                return new SessionRegistryImpl();
        }

        @Bean
        public HttpSessionEventPublisher httpSessionEventPublisher() {
                return new HttpSessionEventPublisher();
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http, LoginSuccessHandler loginSuccessHandler,
                        LoginFailureHandler loginFailureHandler, SessionRegistry sessionRegistry) throws Exception {
                http
                                .sessionManagement(session -> session.sessionConcurrency(concurrency -> concurrency
                                                .maximumSessions(-1)
                                                .sessionRegistry(sessionRegistry)
                                                .expiredUrl("/login?expired")))
                                .formLogin(login -> login
                                                .loginPage("/login")
                                                .successHandler(loginSuccessHandler)
                                                .failureHandler(loginFailureHandler)
                                                .permitAll())
                                .logout(logout -> logout
                                                .logoutSuccessUrl("/"))
                                .authorizeHttpRequests(authz -> authz
                                                .requestMatchers("/").permitAll()
                                                .requestMatchers("/login", "/login/verify").permitAll()
                                                .requestMatchers("/articles/new").authenticated()
                                                .requestMatchers("/articles/*/edit").authenticated()
                                                .requestMatchers("/articles/*/delete").authenticated()
                                                .requestMatchers("/articles/*").permitAll()
                                                .requestMatchers("/h2-console/**").permitAll()
                                                .requestMatchers("/admin/**").hasRole("ADMIN")
                                                .anyRequest().authenticated())
                                .csrf(csrf -> csrf
                                                .ignoringRequestMatchers("/h2-console/**"))
                                .headers(headers -> headers
                                                .frameOptions(frameOptions -> frameOptions
                                                                .sameOrigin()));
                return http.build();
        }
}
