package com.thegoweb.archapi.security.filter;

import com.thegoweb.archapi.security.component.TokenProvider;
import com.thegoweb.archapi.security.dto.AccessToken;
import com.thegoweb.archapi.security.session.Session;
import com.thegoweb.archapi.security.session.UserDetailService;
import com.thegoweb.archapi.security.session.UserSession;
import com.thegoweb.archapi.shared.utils.StringUtil;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final TokenProvider tokenProvider;
    private final UserDetailService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        jwtAuth(request);

        filterChain.doFilter(request, response);
    }

    private void jwtAuth(HttpServletRequest request){
        String jwt = parseJwt(request);
        AccessToken accessToken = tokenProvider.extractAccessToken(jwt);

        if ((accessToken != null) && StringUtil.isNotEmpty(accessToken.userId()) && !UserSession.isUserAuthenticated()) {

            Session session = (Session) userDetailsService.loadUserByUsername(accessToken.userId());

            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    session, null, session.getAuthorities()
            );

            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            UserSession.setUser(authToken);
        }
    }

    private String parseJwt(HttpServletRequest request) {

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        String tokenPrefix = "Bearer ";

        if (StringUtils.isNotEmpty(authHeader) && authHeader.startsWith(tokenPrefix)) {
            return authHeader.substring(tokenPrefix.length());
        }

        return null;
    }
}
