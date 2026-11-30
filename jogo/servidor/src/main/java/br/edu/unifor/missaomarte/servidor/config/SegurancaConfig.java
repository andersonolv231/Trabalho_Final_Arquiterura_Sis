package br.edu.unifor.missaomarte.servidor.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SegurancaConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Relógio injetável: nos testes dá para controlar a expiração do token. */
    @Bean
    public Clock relogio() {
        return Clock.systemUTC();
    }
}
