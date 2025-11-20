package com.skillbiosis.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collection;

@Component
public class RoleBasedAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        // Простой приоритет: ADMIN > MANAGER > USER
        if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ADMIN"))) {
            response.sendRedirect("/html/Admin_MainPage.html");
            return;
        }
        if (authorities.stream().anyMatch(a -> a.getAuthority().equals("MANAGER"))) {
            response.sendRedirect("/html/Manager_MainPage.html");
            return;
        }
        // по умолчанию пользователь
        response.sendRedirect("/html/User_MainPage.html");
    }
}
