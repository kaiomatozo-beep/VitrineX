package com.vitrinex.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.vitrinex.model.Usuario;
import com.vitrinex.repository.UsuarioRepository;

@Configuration
public class DadosIniciaisConfig {

    private static final String EMAIL_INICIAL = "usuario@vitrinex.com";

    @Bean
    public CommandLineRunner criarUsuarioInicial(UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            if (!usuarioRepository.existsByEmailIgnoreCase(EMAIL_INICIAL)) {
                usuarioRepository.save(new Usuario(
                        "Usuário VitrineX",
                        EMAIL_INICIAL,
                        passwordEncoder.encode("123456"),
                        true));
            }
        };
    }
}
