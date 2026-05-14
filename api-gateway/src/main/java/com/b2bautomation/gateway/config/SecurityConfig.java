package com.b2bautomation.gateway.config;

import com.b2bautomation.gateway.client.AuthServiceClient;
import com.b2bautomation.gateway.dto.AuthUserViewDto;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestClientException;

import java.util.Set;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        .requestMatchers("/login", "/register").permitAll()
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
                        .loginPage("/login")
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
    public UserDetailsService userDetailsService(AuthServiceClient authServiceClient) {
        return username -> {
            try {
                AuthUserViewDto user = authServiceClient.getAuthUserByUsername(username);
                if (user == null || user.getPasswordHash() == null) {
                    throw new UsernameNotFoundException("User not found: " + username);
                }

                Set<String> roles = user.getRoles() != null ? user.getRoles() : Set.of();

                return User.withUsername(user.getUsername())
                        .password(user.getPasswordHash())
                        .disabled(Boolean.FALSE.equals(user.getActive()))
                        .roles(roles.toArray(String[]::new))
                        .build();
            } catch (RestClientException | IllegalArgumentException ex) {
                throw new UsernameNotFoundException("User not found: " + username, ex);
            }
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
