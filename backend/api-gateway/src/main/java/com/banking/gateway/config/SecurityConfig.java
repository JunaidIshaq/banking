package com.banking.gateway.config;

import com.banking.common.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Security configuration for the API Gateway.
 * CORS is handled via globalcors configuration in application.yml
 */
@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtTokenProvider jwtTokenProvider;

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
                // Disable CSRF for API endpoints
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                // Add JWT validation
                .addFilterAt(new JwtValidationFilter(jwtTokenProvider), SecurityWebFiltersOrder.AUTHENTICATION)
                .authorizeExchange(exchanges -> exchanges
                        // Allow unauthenticated access to auth endpoints
                        .pathMatchers("/api/auth/**").permitAll()
                        // Allow unauthenticated access to transaction endpoints
                        .pathMatchers("/api/transactions/**").permitAll()
                        // Allow unauthenticated access to account endpoints
                        .pathMatchers("/api/accounts/**").permitAll()
                        // Allow unauthenticated access to statement endpoints
                        .pathMatchers("/api/statements/**").permitAll()
                        // Allow unauthenticated access to card endpoints
                        .pathMatchers("/api/cards/**").permitAll()
                        // Allow unauthenticated access to loan endpoints
                        .pathMatchers("/api/loans/**").permitAll()
                        // Allow unauthenticated access to notification endpoints
                        .pathMatchers("/api/notifications/**").permitAll()
                        // Allow unauthenticated access to exchange endpoints
                        .pathMatchers("/api/exchange/**").permitAll()
                        // Allow unauthenticated access to user endpoints
                        .pathMatchers("/api/users/**").permitAll()
                        // Allow unauthenticated access to actuator endpoints
                        .pathMatchers("/actuator/**").permitAll()
                        // Allow preflight OPTIONS requests for all paths
                        .pathMatchers("OPTIONS", "/**").permitAll()
                        // All other requests require authentication
                        .anyExchange().authenticated()
                );
        
        return http.build();
    }
}
