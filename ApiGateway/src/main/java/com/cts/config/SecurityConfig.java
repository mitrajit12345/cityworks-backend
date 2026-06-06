package com.cts.config;
 
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
 
import com.cts.utility.JwtAuthenticationFilter;
 
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
 
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
 
    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }
 
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http) {
 
        return http
            // Fixes compilation error and lets application.properties
            // handle CORS natively
            .cors(cors -> cors.disable())
 
            // Disable CSRF as we use stateless JWT authentication tokens
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
 
            // Authorization rules
            .authorizeExchange(exchanges -> exchanges
 
                // Allow preflight HTTP OPTIONS checks safely
                .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
 
                // Public endpoints
                .pathMatchers(
                    "/api/auth/**",
                    "/swagger-ui/index.html",
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs",
                    "/v3/api-docs/**",
                    "/swagger-resources/**",
                    "/webjars/**",
                    "/api/notifications/**"
                ).permitAll()
 
                // Public endpoint for microservice backend logging
                .pathMatchers(HttpMethod.POST, "/api/audit-logs").permitAll()
                .pathMatchers("/api/inspection_record/**", "/api/maintenance_records/**").permitAll() 
 
                // All remaining routes are protected by default
                .anyExchange().authenticated()
            )
 
            // Inject custom JWT filter at the Authentication step level
            .addFilterAt(
                jwtAuthenticationFilter,
                SecurityWebFiltersOrder.AUTHENTICATION
            )
 
            .build();
    }
 
    // Secure Password Encoder Bean for system context processing
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
 