package com.yourapp.taskmanager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

@Configuration
// @EnableJpaAuditing - REMOVE THIS LINE (already in main app)
public class AppConfig {

    @Bean
    public AuditorAware<String> auditorAware() {
        return () -> {
            try {
                Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
                if (principal instanceof UserDetails) {
                    return Optional.of(((UserDetails) principal).getUsername());
                }
                return Optional.of("SYSTEM");
            } catch (Exception e) {
                return Optional.of("SYSTEM");
            }
        };
    }
}