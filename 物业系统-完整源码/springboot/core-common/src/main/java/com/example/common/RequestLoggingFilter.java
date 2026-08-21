package com.example.common;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Records request timing and status without logging credentials or request bodies. */
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        long started = System.nanoTime();
        try {
            filterChain.doFilter(request, response);
        } finally {
            long elapsedMs = (System.nanoTime() - started) / 1_000_000;
            String principal = request.getUserPrincipal() == null
                    ? "anonymous" : request.getUserPrincipal().getName();
            log.info("request method={} uri={} status={} durationMs={} remote={}",
                    request.getMethod(), request.getRequestURI(), response.getStatus(), elapsedMs,
                    request.getRemoteAddr());
            log.info("audit principal={} method={} uri={} status={}",
                    principal, request.getMethod(), request.getRequestURI(), response.getStatus());
        }
    }
}
