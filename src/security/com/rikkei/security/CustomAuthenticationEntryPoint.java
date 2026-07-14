package com.rikkei.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, 
                         AuthenticationException authException) throws IOException {
        
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        
        String errorCode = determineErrorCode(authException);
        String errorMessage = determineErrorMessage(authException);
        
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now().format(formatter));
        errorResponse.put("status", HttpServletResponse.SC_UNAUTHORIZED);
        errorResponse.put("error", errorCode);
        errorResponse.put("message", errorMessage);
        errorResponse.put("path", request.getRequestURI());
        
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }

    private String determineErrorCode(AuthenticationException authException) {
        String message = authException.getMessage();
        
        if (message == null) {
            return "AUTHENTICATION_FAILED";
        }
        
        if (message.contains("Authorization header is missing") || message.contains("missing or invalid")) {
            return "MISSING_TOKEN";
        } else if (message.contains("Token is empty")) {
            return "EMPTY_TOKEN";
        } else if (message.contains("Token validation failed")) {
            return "INVALID_TOKEN";
        } else if (message.contains("expired")) {
            return "TOKEN_EXPIRED";
        } else if (message.contains("unexpected error")) {
            return "INTERNAL_ERROR";
        }
        
        return "AUTHENTICATION_FAILED";
    }

    private String determineErrorMessage(AuthenticationException authException) {
        String message = authException.getMessage();
        return message != null ? message : "Authentication failed";
    }
}
