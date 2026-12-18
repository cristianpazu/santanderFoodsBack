package com.example.santanderfoods.santanderfoods.Security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

  private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);


  @Bean
    public PasswordEncoder passwordEncoder(){
      return new BCryptPasswordEncoder();
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
      CorsConfiguration configuration = new CorsConfiguration();
      configuration.setAllowedOriginPatterns(List.of("*"));
      configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
      configuration.setAllowedHeaders(List.of("*"));
      configuration.setExposedHeaders(List.of("Authorization"));

      UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
      source.registerCorsConfiguration("/**", configuration);
      return source;
  }

  @Bean
  public SecurityFilterChain securityFilterChain(
          HttpSecurity http,
          JwtAuthenticationFilter jwtAuthenticationFilter,
          JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint
  ) throws Exception {
      http
              .csrf(csrf -> csrf.disable())
              .cors(cors -> {})
              .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
              .exceptionHandling(exception -> exception
                      .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                      .accessDeniedHandler((request, response, accessDeniedException) -> {
                          Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                          log.warn("Request forbidden method={} path={} principal={} authorities={}",
                                  request.getMethod(),
                                  request.getRequestURI(),
                                  authentication == null ? "anonymous" : authentication.getName(),
                                  authentication == null ? List.of() : authentication.getAuthorities());
                          response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                          response.setCharacterEncoding("UTF-8");
                          response.setContentType("application/json");
                          response.getWriter().write(
                                  "{\"mensaje\":\"No tienes el rol requerido para acceder a este recurso\"}");
                      }))
              .authorizeHttpRequests(authorize -> authorize
                      .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                      .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                      .requestMatchers("/autenticacion/login").permitAll()
                      .requestMatchers(HttpMethod.GET, "/restaurantes/listar/restaurantes/**").permitAll()
                      .requestMatchers(HttpMethod.GET, "/restaurantes/consultar/restaurantes/**").permitAll()
                      .requestMatchers(HttpMethod.POST, "/pedidos/registrar").permitAll()
                      .requestMatchers(HttpMethod.GET, "/admin/restaurantes").hasRole("ADMIN_PLATAFORMA")
                      .requestMatchers(HttpMethod.POST, "/admin/restaurantes/registrar").hasRole("ADMIN_PLATAFORMA")
                      .requestMatchers(HttpMethod.POST, "/restaurantes/registrar/restaurantes").hasRole("ADMIN_PLATAFORMA")
                      .requestMatchers(HttpMethod.PATCH, "/restaurantes/*/activar").hasRole("ADMIN_PLATAFORMA")
                      .requestMatchers(HttpMethod.PATCH, "/restaurantes/*/inactivar").hasRole("ADMIN_PLATAFORMA")
                      .requestMatchers("/permisos/**").hasRole("ADMIN_PLATAFORMA")
                      .requestMatchers("/usuarios", "/usuarios/**").hasRole("ADMIN_RESTAURANTE")
                      .anyRequest().authenticated()
              )
              .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

      return http.build();
  }

  @Bean
  public FilterRegistrationBean<JwtAuthenticationFilter> jwtAuthenticationFilterRegistration(
          JwtAuthenticationFilter jwtAuthenticationFilter
  ) {
      FilterRegistrationBean<JwtAuthenticationFilter> registration =
              new FilterRegistrationBean<>(jwtAuthenticationFilter);
      registration.setEnabled(false);
      return registration;
  }

}
