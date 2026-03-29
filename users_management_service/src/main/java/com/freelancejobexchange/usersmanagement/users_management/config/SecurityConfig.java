package com.freelancejobexchange.usersmanagement.users_management.config;

import com.freelancejobexchange.usersmanagement.users_management.config.filter.JwtRequestFilter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig
{
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtRequestFilter jwtRequestFilter;

    public SecurityConfig(@Qualifier("myUserService") UserDetailsService userDetailsService,
                          JwtRequestFilter jwtRequestFilter)
    {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.jwtRequestFilter = jwtRequestFilter;
    }

    @Bean
    public AuthenticationManager authenticationManager()
    {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(userDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(authenticationProvider);
    }

    private final String[] allUsersAccessDenied =
            {
                    "/authentification/register",
                    "/authentification/login",
                    "/users/getAllContractors",
                    "/users/getAllCustomers",
                    "/api-docs",
                    "/users/getLoginById"
            };

    private final String[] onlyAdminsAccessDenied =
            {
                    "/authentification/admin",
                    "/users/blockUser"
            };
    private final String[] onlyCustomersAccessDenied =
            {
                    "/authentification/customer"

            };
    private final String[] onlyContractorsAccessDenied =
            {
                    "/authentification/contractor"
            };
    private final String[] onlyAuthorizedAccessDenied =
            {
            };
    private final String[] onlyContractorsAndCustomersAccessDenied =
            {
                    "/users/confirmUserEmail",
                    "/users/addUserProfileDescription",
                    "/users/editUserPassword",
                    "/users/editUserLogin",
                    "/users/editUserEmail",
                    "/users/getMyId"
            };

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception
    {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                    .requestMatchers(HttpMethod.GET, "/").permitAll()
                    .requestMatchers(allUsersAccessDenied)
                        .permitAll()
                    .requestMatchers(onlyAdminsAccessDenied).hasAuthority("ADMIN")
                    .requestMatchers(onlyCustomersAccessDenied).hasAuthority("CUSTOMER")
                    .requestMatchers(onlyContractorsAccessDenied).hasAuthority("CONTRACTOR")
                    .requestMatchers(onlyContractorsAndCustomersAccessDenied).hasAnyAuthority("CUSTOMER", "CONTRACTOR")
                    .requestMatchers(onlyAuthorizedAccessDenied).authenticated()
                    .anyRequest().permitAll()
            )
        ;
        http.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return passwordEncoder;
    }
}
