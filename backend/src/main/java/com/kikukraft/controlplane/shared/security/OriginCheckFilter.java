package com.kikukraft.controlplane.shared.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * CSRF defence for the cookie-based endpoints, alongside SameSite=Strict.
 * Browsers always send Origin on a POST; other clients may omit it.
 */
class OriginCheckFilter extends OncePerRequestFilter {

    private static final String AUTH_PATH = "/api/v1/auth/";

    private final List<String> allowedOrigins;
    private final AccessDeniedHandler denied;

    OriginCheckFilter(List<String> allowedOrigins, AccessDeniedHandler denied) {
        this.allowedOrigins = List.copyOf(allowedOrigins);
        this.denied = denied;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return !"POST".equals(request.getMethod()) || !path.startsWith(AUTH_PATH);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String origin = request.getHeader(HttpHeaders.ORIGIN);
        if (origin != null && !allowedOrigins.contains(origin)) {
            denied.handle(request, response, new AccessDeniedException("Origin not allowed"));
            return;
        }
        chain.doFilter(request, response);
    }
}
