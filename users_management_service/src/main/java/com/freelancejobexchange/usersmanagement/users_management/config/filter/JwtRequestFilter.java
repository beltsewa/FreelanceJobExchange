package com.freelancejobexchange.usersmanagement.users_management.config.filter;

import com.freelancejobexchange.usersmanagement.users_management.config.JwtTokenUtil;
import com.freelancejobexchange.usersmanagement.users_management.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    private final UserService userDetailsService;

    private final JwtTokenUtil jwtTokenUtil;

    public JwtRequestFilter(@Qualifier("myUserService") UserService userDetailsService,
                            JwtTokenUtil jwtTokenUtil)
    {
        this.userDetailsService = userDetailsService;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException
    {
        //Key
        String authHeader = request.getHeader("Authorization");

        String username = null;
        String jwt = null;
        if(authHeader != null && authHeader.startsWith("Bearer "))
        {
            jwt = authHeader.substring(7);// Убираем "Bearer "
            try
            {
                username = jwtTokenUtil.getUsernameFromToken(jwt);
            }
            catch (Exception ex){
                System.out.println("Token is invalid: " + ex.getMessage());
            }
        }

        if(username != null && SecurityContextHolder.getContext().getAuthentication() == null)
        {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            if(jwtTokenUtil.validateToken(jwt, userDetails))
            {
                // Создаем объект аутентификации
                UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );
                token.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(token);
            }
        }
        filterChain.doFilter(request, response);
    }
}
