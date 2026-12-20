package net.urumbu.phys_lab_ms.config;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Value("${app.cors.allowed-origins:http://localhost:5173}")
    private String allowedOriginsRaw;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(withDefaults())
                // Stateless bearer-token API; CSRF is disabled because cookies are not used for API auth
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.getWriter().write("{\"code\":\"UNAUTHORIZED\",\"message\":\"Authentication required\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.getWriter().write("{\"code\":\"FORBIDDEN\",\"message\":\"Access denied\"}");
                        })
                )
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/set-password", "/api/auth/oauth2/exchange").permitAll()
                        .requestMatchers(HttpMethod.GET, "/oauth2/**", "/login/oauth2/**", "/actuator/health").permitAll()
                        .requestMatchers("/api/auth/register/**").hasRole("STAFF")
                        .requestMatchers("/api/reports/**").hasRole("STAFF")
                        .requestMatchers("/api/staff/**").hasRole("STAFF")
                        .requestMatchers(HttpMethod.GET, "/api/students/public").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/students/**").hasAnyRole("STAFF", "TEACHER", "STUDENT")
                        .requestMatchers("/api/students/**").hasRole("STAFF")
                        .requestMatchers(HttpMethod.GET, "/api/teachers/**").hasAnyRole("STAFF", "TEACHER")
                        .requestMatchers("/api/teachers/**").hasRole("STAFF")
                        .requestMatchers(HttpMethod.GET, "/api/batches/**").hasAnyRole("STAFF", "TEACHER", "STUDENT")
                        .requestMatchers("/api/batches/**").hasRole("STAFF")
                        .requestMatchers(HttpMethod.GET, "/api/experiments_list", "/api/experiments_list/**").hasAnyRole("STAFF", "TEACHER", "STUDENT")
                        .requestMatchers("/api/experiments_list", "/api/experiments_list/**").hasRole("STAFF")
                        .requestMatchers(HttpMethod.GET, "/api/sessions", "/api/sessions/**", "/api/attendance-records", "/api/attendance-records/**", "/api/experiment-records", "/api/experiment-records/**").hasAnyRole("STAFF", "TEACHER", "STUDENT")
                        .requestMatchers("/api/sessions", "/api/sessions/**", "/api/attendance-records", "/api/attendance-records/**", "/api/experiment-records", "/api/experiment-records/**").hasAnyRole("STAFF", "TEACHER")
                        .requestMatchers(HttpMethod.GET, "/api/complaints/**").hasAnyRole("STAFF", "TEACHER", "STUDENT")
                        .requestMatchers(HttpMethod.POST, "/api/complaints/**").hasAnyRole("STAFF", "TEACHER", "STUDENT")
                        .requestMatchers("/api/complaints/**").hasAnyRole("STAFF", "TEACHER")
                        .requestMatchers("/api/notifications/**", "/api/calendar/**").hasAnyRole("STAFF", "TEACHER", "STUDENT")
                        .anyRequest().authenticated()
                )
                .headers(headers -> headers
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .preload(true)
                                .maxAgeInSeconds(31_536_000)
                        )
                        .frameOptions(frame -> frame.deny())
                        .referrerPolicy(ref -> ref.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
                        .contentTypeOptions(withDefaults())
                )
                .oauth2Login(oauth2 -> oauth2
                        .successHandler(oAuth2LoginSuccessHandler)
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        List<String> origins = Arrays.stream(allowedOriginsRaw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        configuration.setAllowedOrigins(origins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
