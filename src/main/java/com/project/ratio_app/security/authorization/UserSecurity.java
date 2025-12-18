package com.project.ratio_app.security.authorization;
import org.springframework.security.core.Authentication;

import org.springframework.stereotype.Component;

import com.project.ratio_app.security.userDetails.CustomUserDetails;

@Component("userSecurity")
public class UserSecurity {

    public boolean isSelf(Long userId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof CustomUserDetails customUser) {
            return customUser.getId().equals(userId);
        }

        return false;
    }
}
