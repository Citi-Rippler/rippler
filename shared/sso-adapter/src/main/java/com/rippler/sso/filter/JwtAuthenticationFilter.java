package com.rippler.sso.filter;

import com.rippler.sso.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filter to validate JWT tokens and inject claims into request headers.
 */
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtDecoder jwtDecoder;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            
            try {
                Jwt jwt = jwtDecoder.decode(token);
                
                // Create authentication object
                Authentication authentication = new JwtAuthenticationToken(jwt);
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                // Extract claims and inject into headers for downstream services
                String userId = JwtUtil.extractClaim(jwt, "sub");
                String username = JwtUtil.extractClaim(jwt, "preferred_username");
                String email = JwtUtil.extractClaim(jwt, "email");
                String roles = JwtUtil.extractListClaim(jwt, "roles");
                String groups = JwtUtil.extractListClaim(jwt, "groups");
                
                // Inject headers
                if (userId != null) {
                    request.setAttribute("x-rippler-user-id", userId);
                }
                if (username != null) {
                    request.setAttribute("x-rippler-username", username);
                }
                if (email != null) {
                    request.setAttribute("x-rippler-email", email);
                }
                if (roles != null) {
                    request.setAttribute("x-rippler-roles", roles);
                }
                if (groups != null) {
                    request.setAttribute("x-rippler-groups", groups);
                }
                
                log.debug("JWT validated for user: {}", username);
                
            } catch (Exception e) {
                log.error("JWT validation failed: {}", e.getMessage());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Invalid or expired token");
                return;
            }
        }
        
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // Skip filter for health check endpoints
        return path.startsWith("/actuator") || 
               path.equals("/health") || 
               path.equals("/api/v1/health");
    }
}
