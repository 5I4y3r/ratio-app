package com.project.ratio_app.security.jwt;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.project.ratio_app.config.GlobalExceptionHandler;
import com.project.ratio_app.model.User;
import com.project.ratio_app.repository.UserRepository;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter{
    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public JwtAuthFilter(UserDetailsService userDetailsService, JwtUtil jwtUtil,
        UserRepository userRepository){
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
        FilterChain filterChain) throws ServletException, IOException {
        try {
            String authHeader = request.getHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);

                if (SecurityContextHolder.getContext().getAuthentication() == null
                        && jwtUtil.validateToken(token)) {
                    
                    
                    Long userIdFromToken = jwtUtil.extractUserId(token);
                    String usernameFromToken = jwtUtil.extractUsername(token);
                    
                    User user = userRepository.findById(userIdFromToken)
                        .orElseThrow(() -> new BadCredentialsException("User no longer exists"));

                    if (!user.getUsername().equals(usernameFromToken)) {
                        throw new BadCredentialsException("Token does not match user");
                    }

                    UserDetails userDetails = userDetailsService.loadUserByUsername(usernameFromToken);

                    UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                        );

                    authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }

        } catch (JwtException | BadCredentialsException | UsernameNotFoundException ex) {
            SecurityContextHolder.clearContext();
            log.debug("Authentication failed: {}", ex.getMessage());
        }

        filterChain.doFilter(request, response);
    }

}
