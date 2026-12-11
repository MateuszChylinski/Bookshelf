package com.example.bookshelf.config;

import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@AllArgsConstructor
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final PasswordEncoderConfig passwordEncoderConfig;
    private final AuthenticatorVerifier authenticatorVerifier;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity security) throws Exception {
        security.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/js/**").permitAll()
                        .requestMatchers("/css/**").permitAll()
                        .requestMatchers("/login").permitAll()
                        .requestMatchers("/register").permitAll()
                        .requestMatchers("/getBooks").permitAll()
                        .requestMatchers("/books/search").permitAll()
                        .requestMatchers("/books/details/{id}").permitAll()
                        .requestMatchers("/books/details/{id}/note").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/verify").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin((form) -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/myaccount", true)
                        .failureHandler(authenticatorVerifier)
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/getBooks")
                        .permitAll());

        return security.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(userDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoderConfig.encoder());

        // PRECHECK - before password is compared; but given right username (?)
        authenticationProvider.setPreAuthenticationChecks(user -> {
            if (!user.isAccountNonLocked()) {
                throw new LockedException("Account is locked");
            }
            if (!user.isAccountNonExpired()) {
                throw new AccountExpiredException("Account has expired");
            }
        });

        // POST CHECK;
        authenticationProvider.setPostAuthenticationChecks(postAuthenticationUser -> {
            if (!postAuthenticationUser.isEnabled()) {
                throw new DisabledException("Account is disabled");
            }
            if (!postAuthenticationUser.isCredentialsNonExpired()) {
                throw new CredentialsExpiredException("Credentials have expired");
            }
        });

        return authenticationProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity.getSharedObject(AuthenticationManagerBuilder.class)
                .authenticationProvider(authenticationProvider())
                .build();
    }
}