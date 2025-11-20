package com.skillbiosis.service;

import com.skillbiosis.model.User;
import com.skillbiosis.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    /**
     * Получает объект Authentication.
     */
    private Authentication getAuth() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * Возвращает email текущего пользователя.
     * Если пользователь не авторизован — возвращает null.
     */
    public String getCurrentUserEmail() {
        Authentication auth = getAuth();
        if (auth == null || !auth.isAuthenticated() 
            || auth.getPrincipal().equals("anonymousUser")) {
            return null;
        }
        return auth.getName(); // email — это username в Spring Security
    }

    /**
     * Возвращает текущего пользователя из БД.
     */
    public User getCurrentUser() {
        String email = getCurrentUserEmail();
        if (email == null) return null;

        return userRepository.findByEmail(email).orElse(null);
    }

    /**
     * Возвращает ID текущего пользователя.
     */
    public Long getCurrentUserId() {
        User user = getCurrentUser();
        return user != null ? user.getId() : null;
    }

    /**
     * Возвращает текущего пользователя или бросает исключение.
     */
    public User getRequiredCurrentUser() {
        User user = getCurrentUser();
        if (user == null) {
            throw new RuntimeException("User is not authenticated.");
        }
        return user;
    }
}
