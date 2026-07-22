package com.ecommerce.orderservice.config;

import com.ecommerce.orderservice.security.JwtAuthenticationEntryPoint;
import com.ecommerce.orderservice.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//
//        http
//                .csrf(csrf -> csrf.disable())
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers(
//                                "/swagger-ui/**",
//                                "/swagger-ui.html",
//                                "/v3/api-docs/**",
//                                "/api-docs/**"
//                        ).permitAll()
//                        .anyRequest().permitAll()
//                );
//
//        return http.build();
//    }

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http.csrf(csrf -> csrf.disable())

                .exceptionHandling(exception ->
                        exception.authenticationEntryPoint(jwtAuthenticationEntryPoint))

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/api-docs/**"
                        ).permitAll()

                        // CUSTOMER & ADMIN can place orders
                        .requestMatchers(HttpMethod.POST,
                                "/api/orders/place-order")
                        .hasAnyRole("CUSTOMER", "ADMIN")

                        // CUSTOMER & ADMIN can view orders
                        .requestMatchers(HttpMethod.GET,
                                "/api/orders/**")
                        .hasAnyRole("CUSTOMER", "ADMIN")

                        // CUSTOMER can cancel
                        .requestMatchers(HttpMethod.PUT,
                                "/api/orders/*/cancel")
                        .hasAnyRole("CUSTOMER", "ADMIN")

                        // ADMIN AND CUSTOMER only
                        .requestMatchers(HttpMethod.PUT,
                                "/api/orders/*/order-status")
                        .hasAnyRole("CUSTOMER", "ADMIN")

                        // Admin AND Customer
                        .requestMatchers(HttpMethod.PUT,
                                "/api/orders/*/cancel-after-refund")
                        .hasAnyRole("CUSTOMER", "ADMIN")

                        // ADMIN AND CUSTOMER only
                        .requestMatchers(HttpMethod.PUT,
                                "/api/orders/*/payment-status")
                        .hasAnyRole("CUSTOMER", "ADMIN")

                        .anyRequest()
                        .authenticated());

        http.addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
