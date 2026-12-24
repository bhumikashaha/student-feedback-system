package com.institute.feedback.config;

import com.institute.feedback.entity.Role;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    @SuppressWarnings("deprecation")
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }

    @Bean
    public AccessDeniedHandler customAccessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            request.getRequestDispatcher("/403").forward(request, response);
        };
    }

    @Bean
    @Order(1)
    public SecurityFilterChain principalFilterChain(HttpSecurity http) throws Exception {
        RoleAuthenticationProvider provider = new RoleAuthenticationProvider(
                userDetailsService, passwordEncoder(), Role.PRINCIPAL);

        http
                .securityMatcher("/principal/**")
                .authenticationManager(new ProviderManager(provider))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/principal/login").permitAll()
                        .anyRequest().hasRole("PRINCIPAL")
                )
                .formLogin(form -> form
                        .loginPage("/principal/login")
                        .loginProcessingUrl("/principal/login")
                        .defaultSuccessUrl("/principal/dashboard", true)
                        .failureUrl("/principal/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/principal/logout")
                        .logoutSuccessUrl("/principal/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedHandler(customAccessDeniedHandler())
                );

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain hodFilterChain(HttpSecurity http) throws Exception {
        RoleAuthenticationProvider provider = new RoleAuthenticationProvider(
                userDetailsService, passwordEncoder(), Role.HOD);

        http
                .securityMatcher("/hod/**")
                .authenticationManager(new ProviderManager(provider))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/hod/login").permitAll()
                        .anyRequest().hasRole("HOD")
                )
                .formLogin(form -> form
                        .loginPage("/hod/login")
                        .loginProcessingUrl("/hod/login")
                        .defaultSuccessUrl("/hod/dashboard", true)
                        .failureUrl("/hod/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/hod/logout")
                        .logoutSuccessUrl("/hod/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedHandler(customAccessDeniedHandler())
                );

        return http.build();
    }

    @Bean
    @Order(3)
    public SecurityFilterChain studentFilterChain(HttpSecurity http) throws Exception {
        RoleAuthenticationProvider provider = new RoleAuthenticationProvider(
                userDetailsService, passwordEncoder(), Role.STUDENT);

        http
                .securityMatcher("/student/**")
                .authenticationManager(new ProviderManager(provider))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/student/login").permitAll()
                        .anyRequest().hasRole("STUDENT")
                )
                .formLogin(form -> form
                        .loginPage("/student/login")
                        .loginProcessingUrl("/student/login")
                        .defaultSuccessUrl("/student/dashboard", true)
                        .failureUrl("/student/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/student/logout")
                        .logoutSuccessUrl("/student/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedHandler(customAccessDeniedHandler())
                );

        return http.build();
    }

    @Bean
    @Order(4)
    public SecurityFilterChain defaultFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/403", "/error", "/css/**", "/js/**", "/webjars/**").permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedHandler(customAccessDeniedHandler())
                );

        return http.build();
    }
}