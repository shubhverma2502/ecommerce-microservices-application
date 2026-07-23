package com.ecommerce.apigateway.security;

import com.ecommerce.apigateway.exception.InvalidJwtException;
import com.ecommerce.apigateway.exception.MissingTokenException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements WebFilter {

    private final JwtService jwtService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange,
                             WebFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();

        if (isPublicEndpoint(path)) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {

            throw new MissingTokenException(
                    "JWT token is missing"
            );
        }

        String token = authHeader.substring(7);

        if (!jwtService.validateToken(token)) {

            throw new InvalidJwtException(
                    "Invalid or expired JWT token"
            );
        }

        Long userId = jwtService.getUserId(token);
        String username = jwtService.getUsername(token);
        List<String> roles = jwtService.getRoles(token);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        roles.stream()
                                .map(SimpleGrantedAuthority::new)
                                .toList()
                );

        authentication.setDetails(userId);

        return chain.filter(exchange)
                .contextWrite(
                        ReactiveSecurityContextHolder.withAuthentication(authentication)
                );
    }

    private boolean isPublicEndpoint(String path) {
        return path.startsWith("/ecommerce/api/auth/");
    }
}