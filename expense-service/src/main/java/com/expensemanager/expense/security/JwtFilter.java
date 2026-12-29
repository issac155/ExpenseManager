package com.expensemanager.expense.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtFilter extends OncePerRequestFilter {

    public static final String USER_ID = "userId";

    private final JwtVerifier verifier;

    public JwtFilter(JwtVerifier verifier) {
        this.verifier = verifier;
    }

    @Override
    protected boolean shouldNotFilter(
            HttpServletRequest request) {

        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        String header =
                request.getHeader("Authorization");

        Long userId = null;

        if (header != null &&
                header.startsWith("Bearer ")) {

            String token = header.substring(7);

            userId =
                    verifier.userIdFromAccessToken(token);
        }

        if (userId == null) {

            response.setStatus(
                    HttpServletResponse.SC_UNAUTHORIZED
            );

            response.setContentType("application/json");

            response.setCharacterEncoding(
                    StandardCharsets.UTF_8.name()
            );

            response.getWriter().write(
                    "{\"detail\":\"Authentication required.\"}"
            );

            return;
        }

        request.setAttribute(USER_ID, userId);

        chain.doFilter(request, response);
    }
}
