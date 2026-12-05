package com.example.buildsite.config;

import com.example.buildsite.repo.AdminUserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    @Order(1)
    SecurityFilterChain customerChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/customer/**")
            .authorizeHttpRequests(a -> a
                .requestMatchers("/customer/login", "/customer/auth/session").permitAll()
                .anyRequest().hasRole("CUSTOMER"))
            .formLogin(f -> f.disable())
            .logout(l -> l.logoutUrl("/customer/logout").logoutSuccessUrl("/customer/login?logout"));
        return http.build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain adminAndPublic(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
                .requestMatchers("/admin/login").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().permitAll())
            .formLogin(f -> f.loginPage("/admin/login").loginProcessingUrl("/admin/login")
                .defaultSuccessUrl("/admin", true).permitAll())
            .logout(l -> l.logoutUrl("/admin/logout").logoutSuccessUrl("/"));
        return http.build();
    }

    @Bean
    UserDetailsService userDetailsService(AdminUserRepository repository) {
        return username -> repository.findByUsername(username)
            .map(admin -> User.withUsername(admin.getUsername()).password(admin.getPassword()).roles("ADMIN").build())
            .orElseThrow(() -> new UsernameNotFoundException(username));
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
}