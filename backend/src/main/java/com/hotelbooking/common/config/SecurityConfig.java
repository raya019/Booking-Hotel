package com.hotelbooking.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.hotelbooking.common.CustomOauth2Failed;
import com.hotelbooking.common.CustomOauth2Success;
import com.hotelbooking.common.Filter;
import com.hotelbooking.common.exception.CustomAccessDenied;
import com.hotelbooking.common.exception.CustomAuthenticationEntryPoint;

import lombok.RequiredArgsConstructor;

import static org.springframework.security.config.Customizer.withDefaults;

@RequiredArgsConstructor
@EnableWebSecurity
@Configuration
public class SecurityConfig {

        private final CustomOauth2Success customOauth2Success;
        private final CustomAccessDenied customAccessDenied;
        private final CustomAuthenticationEntryPoint authenticationEntryPoint;
        private final CustomOauth2Failed customOauth2Failed;
        private final Filter filter;

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http)
                        throws Exception {
                return http.csrf(AbstractHttpConfigurer::disable)

                                .cors(withDefaults())

                                .authorizeHttpRequests(value -> value
                                                .requestMatchers("/api/auth/**")
                                                .permitAll()
                                                .requestMatchers(
                                                                "/api/rooms/**")
                                                .permitAll()
                                                .requestMatchers(
                                                                "/api/payments/notification")
                                                .permitAll()
                                                .requestMatchers(
                                                                "/uploads/qrcodes/**",
                                                                "/uploads/images/**",
                                                                "/upload/images/**")
                                                .permitAll().anyRequest()
                                                .authenticated())

                                .sessionManagement(value -> value
                                                .sessionCreationPolicy(
                                                                SessionCreationPolicy.STATELESS))

                                .addFilterBefore(filter,
                                                UsernamePasswordAuthenticationFilter.class)

                                .exceptionHandling(value -> value
                                                .authenticationEntryPoint(
                                                                authenticationEntryPoint)
                                                .accessDeniedHandler(
                                                                customAccessDenied))

                                .oauth2Login(value -> value.successHandler(
                                                customOauth2Success)
                                                .failureHandler(customOauth2Failed))

                                .logout(AbstractHttpConfigurer::disable)

                                .build();
        }
}
