package com.institute.feedback.config;

import com.institute.feedback.entity.Role;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

public class RoleAuthenticationProvider implements AuthenticationProvider {

    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final Role requiredRole;

    public RoleAuthenticationProvider(CustomUserDetailsService userDetailsService,
                                      PasswordEncoder passwordEncoder,
                                      Role requiredRole) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.requiredRole = requiredRole;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String rawPassword = authentication.getCredentials().toString();

        UserDetails userDetails;
        try {
            userDetails = userDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException ex) {
            throw new BadCredentialsException("Invalid credentials for this login portal");
        }

        if (!(userDetails instanceof CustomUserDetails customUser)) {
            throw new BadCredentialsException("Invalid credentials for this login portal");
        }

        if (customUser.getUser().getRole() != requiredRole) {
            throw new BadCredentialsException("Invalid credentials for this login portal");
        }

        if (!passwordEncoder.matches(rawPassword, customUser.getPassword())) {
            throw new BadCredentialsException("Invalid credentials for this login portal");
        }

        return new UsernamePasswordAuthenticationToken(
                customUser,
                null,
                customUser.getAuthorities()
        );
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
