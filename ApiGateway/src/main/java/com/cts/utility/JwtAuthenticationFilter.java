package com.cts.utility;
 
import java.util.List;
 
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
 
import reactor.core.publisher.Mono;
 
@Component
public class JwtAuthenticationFilter implements WebFilter {
 
    private final JwtUtil jwtUtil;
 
    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }
 
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
 
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
 
        // 1. Skip preflight OPTIONS requests immediately
        if (request.getMethod() == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }
 
        // 2. CRITICAL BYPASS: Skip public authorization,
        //    registration, and documentation paths
        if (path.startsWith("/api/auth/")
                || path.contains("/swagger")
                || path.contains("/v3/api-docs")) {
            return chain.filter(exchange);
        }
 
        String authHeader = request.getHeaders().getFirst("Authorization");
 
        // 3. Enforce token validation for all secured routes
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                if (jwtUtil.isTokenValid(token)) {
                    String username = jwtUtil.extractUsername(token);
                    String role = jwtUtil.extractRole(token);
 
                    List<GrantedAuthority> authorities = List.of(
                        new SimpleGrantedAuthority("ROLE_" + role)
                    );
 
                    UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                            username, null, authorities
                        );
 
                    // Continue downstream with authenticated session state
                    return chain.filter(exchange)
                        .contextWrite(
                            ReactiveSecurityContextHolder
                                .withAuthentication(authentication)
                        );
                } else {
                    // Token invalid — reject with 401
                    return rejectUnauthorized(exchange);
                }
 
            } catch (Exception e) {
                // Prevent system crashes from invalid or tampered tokens
                System.err.println(
                    "JWT Filtering verification exception: " + e.getMessage()
                );
                return rejectUnauthorized(exchange);
            }
        }
 
        // 4. If no token exists on a secured route,
        //    let Spring Security handle the 401/403 rejection gracefully
        return chain.filter(exchange);
    }
 
    /**
     * Cleanly returns HTTP 401 Unauthorized and
     * completes the response without crashing the app.
     */
    private Mono<Void> rejectUnauthorized(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        return response.setComplete();
    }
}