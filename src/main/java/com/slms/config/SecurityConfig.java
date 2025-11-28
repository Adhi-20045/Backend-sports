package com.slms.config;

import com.slms.security.JwtAuthenticationEntryPoint;
import com.slms.security.JwtAuthenticationFilter;
import com.slms.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.stream.Stream;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private static final String API_PREFIX = "/api";

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private JwtAuthenticationEntryPoint unauthorizedHandler;

    @Bean
    public JwtAuthenticationFilter authenticationJwtTokenFilter() {
        return new JwtAuthenticationFilter();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authz -> authz
                        // Public endpoints
            .requestMatchers(expandPatterns("/auth/**", "/public/**", "/actuator/health", "/swagger-ui/**", "/v3/api-docs/**", "/websocket/**")).permitAll()
                        
                        // Admin endpoints
            .requestMatchers(expandPatterns("/admin/**")).hasRole("ADMIN")
                        
                        // Team Manager endpoints
            .requestMatchers(expandPatterns("/team/**")).hasAnyRole("TEAM_MANAGER", "ADMIN")
                        
                        // Player endpoints
            .requestMatchers(expandPatterns("/player/**")).hasAnyRole("PLAYER", "TEAM_MANAGER", "ADMIN")
                        
                        // Match endpoints (read access for all authenticated users)
            .requestMatchers(expandPatterns("/match/schedule", "/match/live", "/match/stats")).hasAnyRole("FAN", "PLAYER", "TEAM_MANAGER", "ADMIN")
            .requestMatchers(expandPatterns("/match/**")).hasAnyRole("TEAM_MANAGER", "ADMIN")
                        
                        // Ticket endpoints
            .requestMatchers(expandPatterns("/ticket/events", "/ticket/purchase")).hasAnyRole("FAN", "PLAYER", "TEAM_MANAGER", "ADMIN")
            .requestMatchers(expandPatterns("/ticket/**")).hasAnyRole("TEAM_MANAGER", "ADMIN")
                        
                        // Media endpoints (read access for all)
            .requestMatchers(expandPatterns("/media/news", "/media/gallery", "/media/videos")).hasAnyRole("FAN", "PLAYER", "TEAM_MANAGER", "ADMIN")
            .requestMatchers(expandPatterns("/media/**")).hasAnyRole("TEAM_MANAGER", "ADMIN")
                        
                        // All other requests need authentication
                        .anyRequest().authenticated()
                );

        http.authenticationProvider(authenticationProvider());
        http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("http://localhost:3000", "http://localhost:5173", "https://*.netlify.app", "https://*.vercel.app"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    private String[] expandPatterns(String... patterns) {
        return Arrays.stream(patterns)
                .flatMap(pattern -> Stream.of(pattern, prefixWithContextPath(pattern)))
                .distinct()
                .toArray(String[]::new);
    }

    private String prefixWithContextPath(String pattern) {
        if (pattern == null || pattern.isBlank()) {
            return pattern;
        }

        if (pattern.startsWith(API_PREFIX)) {
            return pattern;
        }

        if (pattern.startsWith("/")) {
            return API_PREFIX + pattern;
        }
        return API_PREFIX + "/" + pattern;
    }
}