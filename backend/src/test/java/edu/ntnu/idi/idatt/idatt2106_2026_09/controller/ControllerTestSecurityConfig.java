package edu.ntnu.idi.idatt.idatt2106_2026_09.controller;

import edu.ntnu.idi.idatt.idatt2106_2026_09.security.JwtAuthenticationFilter;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import java.io.IOException;

/**
 * Test-only security support that provides a pass-through JWT filter for MVC slice tests.
 */
@TestConfiguration
public class ControllerTestSecurityConfig {

    /**
     * Provides a no-op JWT authentication filter so MockMvc can load the real security chain
     * without requiring token parsing or repository dependencies.
     *
     * @return pass-through JWT filter
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(null, null) {
            @Override
            protected void doFilterInternal(
                    jakarta.servlet.http.HttpServletRequest request,
                    jakarta.servlet.http.HttpServletResponse response,
                    jakarta.servlet.FilterChain filterChain
            ) throws jakarta.servlet.ServletException, IOException {
                filterChain.doFilter(request, response);
            }
        };
    }
}
