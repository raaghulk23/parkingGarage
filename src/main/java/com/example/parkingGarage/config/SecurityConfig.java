package com.example.parkingGarage.config;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;

import com.example.parkingGarage.JwtFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;
import java.util.List;


@Configuration
public class SecurityConfig {
    @Bean 
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtFilter jwtFilter) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            /* .csrf(AbstractHttpConfigurer::disable)*/
            .csrf(AbstractHttpConfigurer::disable)
                /* .ignoringRequestMatchers("/h2-console/**", "/api/auth/**")
                .disable())*/
            .authorizeHttpRequests((AuthorizationManagerRequestConfigurer) -> AuthorizationManagerRequestConfigurer
                .requestMatchers("/api/auth/**","/h2-console/**").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter,UsernamePasswordAuthenticationFilter.class)
            .headers(headers -> headers.frameOptions(FrameOptionsConfig::disable))
            .sessionManagement((session) -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            );
        return http.build();
    }   

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Set allowed origins (e.g., your frontend application's URL)
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173")); 
        // Use Arrays.asList("*") to allow all origins (less secure, good for testing)
        
        // Set allowed methods (e.g., GET, POST, PUT, DELETE, OPTIONS)
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        
        // Set allowed headers (allows all in this example, adjust as needed)
        configuration.setAllowedHeaders(List.of("*")); 

        // Allow credentials (e.g., cookies, authorization headers).
        // If set to true, you cannot use "*" for allowedOrigins.
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // Apply this configuration to all paths (/**)
        source.registerCorsConfiguration("/**", configuration); 
        return source;
    }
}
