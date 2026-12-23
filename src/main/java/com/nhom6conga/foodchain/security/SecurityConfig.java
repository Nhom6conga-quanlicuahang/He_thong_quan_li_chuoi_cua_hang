package com.nhom6conga.foodchain.security;

import com.nhom6conga.foodchain.common.constant.VaiTroConstant;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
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
                .requestMatchers("/director/**").hasRole(VaiTroConstant.DIRECTOR)
                .requestMatchers("/chain/profit/**", "/chain/revenue/**", "/chain/prices/**")
                    .denyAll()
                .requestMatchers("/chain/**").hasRole(VaiTroConstant.CHAIN_MANAGER)
                .requestMatchers("/store/my-shifts/page", "/store/shifts/my-assignments", "/store/shifts/my-assignments/**")
                .hasRole(VaiTroConstant.CASHIER)
                .requestMatchers("/store/**").hasRole(VaiTroConstant.STORE_MANAGER)
                .requestMatchers("/warehouse/**").hasRole(VaiTroConstant.WAREHOUSE_MANAGER)
                .requestMatchers("/warehouse-staff/**").hasRole(VaiTroConstant.WAREHOUSE_STAFF)
                .requestMatchers("/cashier/**").hasRole(VaiTroConstant.CASHIER)
                .requestMatchers("/customer/**").hasRole(VaiTroConstant.CUSTOMER)
                .requestMatchers("/accounting/*/them", "/accounting/*/*/sua")
                    .hasRole(VaiTroConstant.ACCOUNTANT)
                .requestMatchers(HttpMethod.POST, "/accounting/**")
                    .hasRole(VaiTroConstant.ACCOUNTANT)
                .requestMatchers(HttpMethod.PUT, "/accounting/**")
                    .hasRole(VaiTroConstant.ACCOUNTANT)
                .requestMatchers(HttpMethod.PATCH, "/accounting/**")
                    .hasRole(VaiTroConstant.ACCOUNTANT)
                .requestMatchers(HttpMethod.DELETE, "/accounting/**")
                    .hasRole(VaiTroConstant.ACCOUNTANT)
                .requestMatchers("/accounting/**")
                    .hasAnyRole(VaiTroConstant.DIRECTOR, VaiTroConstant.ACCOUNTANT)
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/"))
            .exceptionHandling(ex -> ex.accessDeniedPage("/403"));

        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
