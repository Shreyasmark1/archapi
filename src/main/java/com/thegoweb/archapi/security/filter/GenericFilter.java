package com.thegoweb.archapi.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class GenericFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String realIp = request.getHeader("X-Real-Ip"); // HTTP header that a nginx adds to a request to indicate the originating IP address of the client
        String userAgent = request.getHeader("User-Agent");
        String appVersion = request.getHeader("X-Client-App-Version");
        String path = request.getRequestURI();

        // some app specific filter logic

        filterChain.doFilter(request, response);
    }
}
