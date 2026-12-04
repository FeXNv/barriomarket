package com.fexsolutions.barriomarket.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SecurityConfigTest {

    @Test
    void noExisteUsuarioEnMemoriaPorDefecto() {
        SecurityConfig config = new SecurityConfig(null);

        assertThatThrownBy(() -> config.userDetailsService().loadUserByUsername("user"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}