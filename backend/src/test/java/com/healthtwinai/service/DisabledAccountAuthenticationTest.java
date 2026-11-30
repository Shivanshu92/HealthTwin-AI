package com.healthtwinai.service;

import com.healthtwinai.dto.AuthRequest;
import com.healthtwinai.entity.Role;
import com.healthtwinai.entity.User;
import com.healthtwinai.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DisabledAccountAuthenticationTest {

    @Test
    void testDisabledUserRejectedByAuthenticationProvider() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User user = new User("disabled@healthtwin.test", encoder.encode("Synthetic-Test-Password"), "Synthetic Disabled", Role.ROLE_PATIENT);
        user.setId("synthetic-disabled-user");
        user.setEnabled(false);

        UserDetailsService userDetailsService = username -> UserPrincipal.create(user);
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(encoder);
        AuthenticationManager authenticationManager = new ProviderManager(provider);

        AuthService authService = new AuthService(authenticationManager, null, null, null, null, encoder, null, null);
        assertThrows(DisabledException.class,
                () -> authService.authenticate(new AuthRequest(user.getEmail(), "Synthetic-Test-Password")));
    }
}
