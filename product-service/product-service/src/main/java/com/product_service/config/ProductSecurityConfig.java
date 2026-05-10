package com.product_service.config;

import com.netflix.discovery.converters.Auto;
import com.product_service.filter.JwtFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class ProductSecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http){
        http
                .csrf(csrf ->csrf.disable())
                .authorizeHttpRequests(
                req->{
                    req.requestMatchers("/api/v1/product/list/categories","/api/v1/product/list/search").permitAll()
                    .requestMatchers("/api/v1/product/add").hasAnyRole("STORE")
                            .anyRequest().authenticated();
                }
        ).httpBasic(Customizer.withDefaults())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
    return http.build();
    }

}
