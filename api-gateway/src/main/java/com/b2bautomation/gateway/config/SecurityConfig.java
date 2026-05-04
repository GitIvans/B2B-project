package com.b2bautomation.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        .requestMatchers("/users", "/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/products", "/categories").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/quotes/*/create-order").hasAnyRole("ADMIN", "SALES_MANAGER")
                        .requestMatchers(HttpMethod.POST, "/quotes/*/approve", "/quotes/*/reject")
                        .hasAnyRole("ADMIN", "APPROVER")
                        .requestMatchers("/orders", "/orders/**").hasAnyRole("ADMIN", "SALES_MANAGER")
                        .requestMatchers("/products", "/products/**", "/quotes", "/quotes/**", "/notifications", "/notifications/**", "/audit-events", "/audit-events/**")
                        .hasAnyRole("ADMIN", "SALES_MANAGER", "APPROVER")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .roles("ADMIN")
                        .build(),
                User.withUsername("sales")
                        .password(passwordEncoder.encode("sales123"))
                        .roles("SALES_MANAGER")
                        .build(),
                User.withUsername("director")
                        .password(passwordEncoder.encode("director123"))
                        .roles("APPROVER")
                        .build()
        );
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
