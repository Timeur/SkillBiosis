package com.skillbiosis.config;

import com.skillbiosis.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final AuthenticationSuccessHandler roleSuccessHandler;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authProvider(PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth
                // static
                .requestMatchers("/css/**", "/js/**", "/images/**", "/uploads/**", "/favicon.ico").permitAll()

                // entrance pages
                .requestMatchers("/html/Login.html", "/html/Register.html").permitAll()

                // FIX: allow registration endpoint
                .requestMatchers("/api/auth/register").permitAll()

                // login processing endpoint
                .requestMatchers("/perform_login").permitAll()

                // other public APIs
                .requestMatchers("/api/ai/**").permitAll()
                .requestMatchers("/api/categories/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()

                // skill create only logged users
                .requestMatchers("/api/skills/create").authenticated()

                // role-based
                .requestMatchers("/html/Admin_Panel.html", "/html/Admin_MainPage.html", "/admin/**")
                    .hasAuthority("ADMIN")

                .requestMatchers("/html/Manager_ApprovalPage.html", "/html/Manager_MainPage.html", "/manager/**")
                    .hasAuthority("MANAGER")

                .requestMatchers("/html/User_MainPage.html", "/html/User_SkillOfferForm.html", "/user/**")
                    .hasAnyAuthority("USER", "MANAGER", "ADMIN")

                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .loginPage("/html/Login.html")
                .loginProcessingUrl("/perform_login")
                .successHandler(roleSuccessHandler)
                .failureUrl("/html/Login.html?error")
                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/html/Login.html?logout")
                .deleteCookies("JSESSIONID")
                .invalidateHttpSession(true)
                .permitAll()
            );

        return http.build();
    }
}
