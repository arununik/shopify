package com.auth.config;
import com.auth.filter.JwtFilter;
import com.auth.service.CustomerUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class AppSecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;


    @Bean
    public PasswordEncoder getEncoder() {
        return new BCryptPasswordEncoder();
    }

    //We can also add the below bean in main method of the spring boot
    //main class also acts as configuration class

    @Bean
    public AuthenticationManager authManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

//
//    @Bean
//

//    public SecurityFilterChain securityConfig1(HttpSecurity http) throws Exception{
//        http.authorizeHttpRequests(
//                req->{
//                    req.anyRequest().permitAll();
//                }
//        );
//        return http.build();
//
//    }
@Bean
public AuthenticationProvider authProvider(
        CustomerUserDetailsService customerUserDetailsService,
        PasswordEncoder passwordEncoder

) {

    DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(customerUserDetailsService);
    authProvider.setPasswordEncoder(getEncoder());

    return authProvider;
}



    @Bean
    public SecurityFilterChain securityConfig(HttpSecurity http) throws Exception{
        http
                .csrf(csrf ->csrf.disable())
                .authorizeHttpRequests(
                req->{ req.requestMatchers("/api/v1/auth/**").permitAll() //(All url containing will be permitted)
                            .requestMatchers("/api/v1/welcome/hi").hasRole("PATIENT")
                            .requestMatchers("/api/v1/auth/admin").hasRole("ADMIN")
                            .anyRequest().authenticated();
                }
        ).httpBasic(Customizer.withDefaults())
        .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();

    }

}
