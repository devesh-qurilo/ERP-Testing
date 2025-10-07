package com.erp.chat_service.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.security.Principal;

@Component
public class WebSocketSecurityConfig {

    @Autowired
    private JwtUtil jwtUtil;

    public boolean validateToken(String token) {
        return jwtUtil.validateToken(token);
    }

    public Long getEmployeeIdFromToken(String token) {
        return jwtUtil.extractEmployeeId(token);
    }

    public Principal createPrincipal(Long employeeId) {
        return new Principal() {
            @Override
            public String getName() {
                return employeeId.toString();
            }
        };
    }
}