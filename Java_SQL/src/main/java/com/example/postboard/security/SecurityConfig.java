package com.example.postboard.security;

import com.example.postboard.user.AppUserRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfException;

/**
 * Reading is public; writing needs an account.
 *
 * <p>Form login at /login, signup at /signup, logout is a POST to /logout.
 * CSRF protection stays on (Thymeleaf adds the hidden field to every form, and
 * static/js/app.js sends the token for the like button).
 *
 * <p>Any new write endpoint has to be added to the authenticated list above;
 * the catch-all is "public" because reading is the default for a public board.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        // Strength 11: the same cost the original app used.
        return new BCryptPasswordEncoder(11);
    }

    @Bean
    UserDetailsService userDetailsService(AppUserRepository users) {
        return username -> users.findByUsernameIgnoreCase(username)
                .map(user -> User.withUsername(user.getUsername())
                        .password(user.getPasswordHash())
                        .authorities(user.getRole())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("No account called " + username));
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /** Kept as a bean so signup can log the new account in straight away. */
    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityContextRepository securityContextRepository)
            throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // the healthcheck in compose.yaml runs without a session
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/favicon.svg", "/error").permitAll()
                        .requestMatchers("/login", "/signup").permitAll()
                        // "continue as guest" is public on purpose: it creates its own account
                        .requestMatchers(HttpMethod.POST, "/guest").permitAll()
                        // writing needs an account: profile, my posts, form, save, update, delete
                        .requestMatchers("/profile").authenticated()
                        .requestMatchers(HttpMethod.GET, "/posts/mine", "/posts/new", "/posts/*/edit")
                        .authenticated()
                        .requestMatchers(HttpMethod.POST, "/posts", "/posts/*", "/posts/*/delete")
                        .authenticated()
                        // everything else is public reading, so a mistyped URL gets a real
                        // 404 page instead of being sent to /login
                        .anyRequest().permitAll())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/posts")
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID"))
                // A page rendered before the session died still holds the old CSRF
                // token. Pressing "Log out" there must land on the login page, not
                // on a 403 error page, so that one case is a redirect.
                .exceptionHandling(denied -> denied.accessDeniedHandler((request, response, exception) -> {
                    if (exception instanceof CsrfException && request.getRequestURI().endsWith("/logout")) {
                        response.sendRedirect(request.getContextPath() + "/login?expired");
                        return;
                    }
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                }))
                .securityContext(context -> context.securityContextRepository(securityContextRepository))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));
        return http.build();
    }
}
