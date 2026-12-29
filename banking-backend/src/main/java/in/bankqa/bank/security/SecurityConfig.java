package in.bankqa.bank.security;

import com.fasterxml.jackson.databind.ObjectMapper;

import in.bankqa.bank.dto.Api.Problem;

import io.jsonwebtoken.*;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Configuration
@SecurityScheme(
        name = "bearer",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class SecurityConfig {
    @Bean
    BCryptPasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain chain(HttpSecurity http, Tokens tokens, ObjectMapper json)
            throws Exception {
        var bearer =
                new OncePerRequestFilter() {
                    @Override
                    protected void doFilterInternal(
                            HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                            throws IOException, ServletException {
                        String header = req.getHeader("Authorization");
                        if (header != null && header.startsWith("Bearer ")) {
                            try {
                                var p = tokens.read(header.substring(7));
                                SecurityContextHolder.getContext()
                                        .setAuthentication(
                                                new UsernamePasswordAuthenticationToken(
                                                        p,
                                                        null,
                                                        List.of(
                                                                new SimpleGrantedAuthority(
                                                                        "ROLE_" + p.role()))));
                            } catch (ExpiredJwtException e) {
                                req.setAttribute("expired", true);
                            } catch (JwtException | IllegalArgumentException ignored) {
                                SecurityContextHolder.clearContext();
                            }
                        }
                        chain.doFilter(req, res);
                    }
                };
        return http.csrf(c -> c.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(
                        r ->
                                r.requestMatchers(
                                                "/actuator/health",
                                                "/swagger-ui/**",
                                                "/swagger-ui.html",
                                                "/v3/api-docs/**",
                                                "/error")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.POST,
                                                "/api/v1/auth/register",
                                                "/api/v1/auth/login")
                                        .permitAll()
                                        .requestMatchers(
                                                "/api/v1/admin/**", "/api/v1/transactions/deposit")
                                        .hasRole("ADMIN")
                                        .requestMatchers("/api/v1/auth/me")
                                        .authenticated()
                                        .anyRequest()
                                        .hasRole("CUSTOMER"))
                .exceptionHandling(
                        h ->
                                h.authenticationEntryPoint(
                                                (req, res, e) ->
                                                        write(
                                                                res,
                                                                json,
                                                                new Problem(
                                                                        401,
                                                                        req.getAttribute("expired")
                                                                                        != null
                                                                                ? "EXPIRED"
                                                                                : "UNAUTHORIZED",
                                                                        "Sign in again")))
                                        .accessDeniedHandler(
                                                (req, res, e) ->
                                                        write(
                                                                res,
                                                                json,
                                                                new Problem(
                                                                        403,
                                                                        "FORBIDDEN",
                                                                        "Access denied"))))
                .addFilterBefore(bearer, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    private void write(HttpServletResponse response, ObjectMapper json, Problem error)
            throws IOException {
        response.setStatus(error.status());
        response.setContentType("application/json");
        json.writeValue(response.getOutputStream(), error);
    }
}
