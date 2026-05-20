package com.carrental.server.security;

import com.carrental.core.security.PasswordEncoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    /**
     * Adapter from Spring Security's PasswordEncoder to our core PasswordEncoder
     * port. Lets Spring Security validate passwords against the same hashes the
     * JavaFX app already wrote (BCrypt).
     */
    @Bean
    public org.springframework.security.crypto.password.PasswordEncoder springPasswordEncoder(
            PasswordEncoder corePasswordEncoder) {
        return new org.springframework.security.crypto.password.PasswordEncoder() {
            @Override public String encode(CharSequence raw) {
                return corePasswordEncoder.encode(raw.toString());
            }
            @Override public boolean matches(CharSequence raw, String encoded) {
                return corePasswordEncoder.matches(raw.toString(), encoded);
            }
        };
    }

    @Bean
    public DaoAuthenticationProvider authProvider(
            UserDetailsService uds,
            org.springframework.security.crypto.password.PasswordEncoder pe) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(uds);
        provider.setPasswordEncoder(pe);
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Public assets and front-office (customer reservations) are open
                .requestMatchers("/", "/login", "/error",
                                 "/webjars/**", "/css/**", "/js/**", "/img/**",
                                 "/public/**").permitAll()

                // Module routes by role authority
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/users/**").hasRole("ADMIN")
                .requestMatchers("/maintenance/**").hasAnyRole("ADMIN", "MANAGER", "MECHANIC")
                .requestMatchers("/billing/**").hasAnyRole("ADMIN", "MANAGER", "AGENT")
                .requestMatchers("/fleet/**").hasAnyRole("ADMIN", "MANAGER", "AGENT", "MECHANIC")
                .requestMatchers("/reservations/**").hasAnyRole("ADMIN", "MANAGER", "AGENT")
                .requestMatchers("/customers/**").hasAnyRole("ADMIN", "MANAGER", "AGENT")
                .requestMatchers("/dashboard/**").authenticated()

                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
            )
            // CSRF stays enabled (default) — Thymeleaf forms include the token automatically
            .headers(headers -> headers
                .frameOptions(f -> f.sameOrigin())   // for any embedded frames
            );

        return http.build();
    }
}
