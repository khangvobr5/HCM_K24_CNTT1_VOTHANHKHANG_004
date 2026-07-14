package com.rikkei.security;

import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private static final String BEARER_PREFIX = "Bearer ";
    private static final int BEARER_PREFIX_LENGTH = BEARER_PREFIX.length();
    private final String SECRET_KEY = "rikkei_secret_key_super_secure_do_not_share";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        try {
            String authHeader = request.getHeader("Authorization");
            
            // Validate Authorization header with comprehensive checks
            String token = extractTokenFromHeader(authHeader);
            
            // Token is null means header validation failed
            if (token == null) {
                throw new AuthenticationException("Authorization header is missing or invalid") {};
            }
            
            // Validate token is not empty after extraction
            if (token.isEmpty()) {
                throw new AuthenticationException("Token is empty") {};
            }
            
            String username = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
            
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Logic set Authentication vào SecurityContext (đã rút gọn)
                // SecurityContextHolder.getContext().setAuthentication(authentication);
            }
            
            filterChain.doFilter(request, response);
            
        } catch (AuthenticationException ex) {
            // Delegate to AuthenticationEntryPoint via ExceptionTranslationFilter
            throw ex;
        } catch (io.jsonwebtoken.JwtException ex) {
            // Convert JWT exceptions to AuthenticationException
            throw new AuthenticationException("Token validation failed: " + ex.getMessage()) {};
        } catch (Exception ex) {
            // Convert any unexpected exceptions to AuthenticationException
            throw new AuthenticationException("An unexpected error occurred during authentication") {};
        }
    }

    /**
     * Safely extract JWT token from Authorization header
     * @param authHeader Authorization header value
     * @return JWT token or null if header is invalid
     */
    private String extractTokenFromHeader(String authHeader) {
        // Check if header is null or empty
        if (!StringUtils.hasText(authHeader)) {
            return null;
        }
        
        // Check if header starts with "Bearer " prefix
        if (!authHeader.startsWith(BEARER_PREFIX)) {
            return null;
        }
        
        // Extract token safely
        String token = authHeader.substring(BEARER_PREFIX_LENGTH);
        
        // Trim whitespace from token
        token = token.trim();
        
        return token;
    }
}
