package com.nhom6conga.foodchain.security;

import com.nhom6conga.foodchain.common.constant.VaiTroConstant;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/403", "/error", "/css/**", "/js/**", "/images/**")
                    .permitAll()
                .requestMatchers("/admin/**").hasRole(VaiTroConstant.SUPER_ADMIN)
                .requestMatchers("/director/**", "/chain/**")
                    .hasAnyRole(VaiTroConstant.CHAIN_MANAGER, VaiTroConstant.AREA_MANAGER)
                .requestMatchers("/warehouse/**", "/warehouse-staff/**")
                    .hasRole(VaiTroConstant.WAREHOUSE_STAFF)
                .requestMatchers("/store/**").hasRole(VaiTroConstant.STORE_MANAGER)
                .requestMatchers("/customer/**").hasRole(VaiTroConstant.CUSTOMER)
                .requestMatchers("/cashier/**").hasRole(VaiTroConstant.CASHIER)
                .requestMatchers("/accounting/**").hasRole(VaiTroConstant.ACCOUNTANT)
                .anyRequest().authenticated()
            )
            .formLogin(Customizer.withDefaults())
            .logout(logout -> logout.logoutSuccessUrl("/"))
            .exceptionHandling(ex -> ex.accessDeniedPage("/403"));

        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}