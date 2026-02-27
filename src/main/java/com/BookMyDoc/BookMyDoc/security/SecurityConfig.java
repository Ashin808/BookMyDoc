package com.BookMyDoc.BookMyDoc.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.BookMyDoc.BookMyDoc.service.CustomUserDetailsService;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    
    @Autowired
    private CustomSuccessHandler successHandler;
    
    @Autowired
    private PasswordEncoder passwordEncoder;


    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
            	    .requestMatchers("/", "/index", "/login", "/register", 
            	                     "/css/**", "/js/**", "/uploads/**").permitAll()
            	    .requestMatchers("/admin/**").hasRole("ADMIN")
            	    .requestMatchers("/doctor/**").hasRole("DOCTOR")
            	    .requestMatchers("/patient/**").hasRole("PATIENT")
            	    .requestMatchers("/patient/my-appointments/cancel/**").hasRole("PATIENT")  // explicit
            	    .requestMatchers("/patient/reschedule/**").hasRole("PATIENT")              // explicit
            	    .anyRequest().authenticated()
            	)
            .formLogin(form -> form
                    .loginPage("/login")
                    .successHandler(successHandler) 
                    .permitAll()
            )
            .logout(logout -> logout
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/login?logout")
                    .permitAll()
            );

        return http.build();
    }

    

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

}
