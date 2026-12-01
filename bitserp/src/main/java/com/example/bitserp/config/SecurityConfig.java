package com.example.bitserp.config;

import com.example.bitserp.auth.JwtAuthFilter;
import com.example.bitserp.shared.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        return username -> userRepository.findByEmail(username)
                .map(user -> new org.springframework.security.core.userdetails.User(
                        user.getEmail(),
                        user.getPasswordHash(),
                        user.getActive(),
                        true, true, true,
                        List.of(new SimpleGrantedAuthority("ROLE_"+user.getRole().getName()))
                ))
                .orElseThrow(() -> new UsernameNotFoundException("No user found with username: " + username));
    }

//    @Bean
//    public AuthenticationProvider authenticationProvider(
//            UserDetailsService userDetailsService,
//            PasswordEncoder passwordEncoder
//    ) {
//        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
//        provider.setPasswordEncoder(passwordEncoder);
//        return provider;
//    }

//    @Bean
//    public AuthenticationManager authenticationManager(
//            AuthenticationConfiguration authenticationConfiguration
//    ) throws Exception {
//        return authenticationConfiguration.getAuthenticationManager();
//    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        jwtGrantedAuthoritiesConverter.setAuthoritiesClaimName("roles");
        jwtGrantedAuthoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwtGrantedAuthoritiesConverter);

        return jwtAuthenticationConverter;
    }

    @Bean
    @Order(2)
    public SecurityFilterChain apiFilterChain(HttpSecurity httpSecurity, JwtAuthFilter jwtAuthFilter) throws Exception {
        httpSecurity.securityMatcher("/api/**")
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/auth/login","/api/auth/register","/api/auth/refresh").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/inventory/products")
                        .hasAnyRole("ADMIN","INV_MANAGER","INV_EMPLOYEE",
                                "SALES_MANAGER","SALES_EMPLOYEE",
                                "PROC_MANAGER","PROC_EMPLOYEE")
                        .requestMatchers(HttpMethod.GET, "/api/inventory/products/**")
                        .hasAnyRole("ADMIN","INV_MANAGER","INV_EMPLOYEE",
                                "SALES_MANAGER","SALES_EMPLOYEE",
                                "PROC_MANAGER","PROC_EMPLOYEE")
                        .requestMatchers("/api/notifications/**").authenticated()
                        .requestMatchers("/api/automation/settings")
                        .hasAnyRole("ADMIN","INV_MANAGER","PROC_MANAGER")
                        .requestMatchers(HttpMethod.GET, "/api/finance/categories")
                        .hasAnyRole("ADMIN","FIN_MANAGER","FIN_EMPLOYEE",
                                "PROC_MANAGER","PROC_EMPLOYEE","ACCOUNTS")
                        .requestMatchers(HttpMethod.GET, "/api/finance/budgets/available")
                        .hasAnyRole("ADMIN","FIN_MANAGER","FIN_EMPLOYEE","PROC_MANAGER","PROC_EMPLOYEE")
                        .requestMatchers("/api/automation/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/inventory/summary-by-location")
                        .hasAnyRole("ADMIN","INV_MANAGER","SALES_MANAGER","PROC_MANAGER")
                        .requestMatchers(HttpMethod.GET, "/api/inventory/by-location/**")
                        .hasAnyRole("ADMIN","INV_MANAGER","SALES_MANAGER")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/inventory/**").hasAnyRole("ADMIN","INV_MANAGER","INV_EMPLOYEE")
                        .requestMatchers("/api/procurement/**").hasAnyRole("ADMIN","PROC_MANAGER","PROC_EMPLOYEE")
                        .requestMatchers("/api/sales/**").hasAnyRole("ADMIN","SALES_MANAGER","SALES_EMPLOYEE")
                        .requestMatchers("/api/finance/tax/**")
                        .hasAnyRole("ADMIN","FIN_MANAGER","FIN_EMPLOYEE",
                                "PROC_MANAGER","SALES_MANAGER","ACCOUNTS")
                        .requestMatchers("/api/finance/**").hasAnyRole("ADMIN","FIN_MANAGER","FIN_EMPLOYEE")
                        .requestMatchers("/api/gis/**").hasAnyRole("ADMIN","INV_MANAGER","PROC_MANAGER","SALES_MANAGER","HR_MANAGER")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter,
                        org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);

        return httpSecurity.build();
    }
}
