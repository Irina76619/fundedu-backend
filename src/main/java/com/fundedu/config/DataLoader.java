package com.fundedu.config;

import com.fundedu.entity.Rol;
import com.fundedu.entity.Usuario;
import com.fundedu.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataLoader {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner seedAdminUser() {
        return args -> {
            String adminEmail = "admin@fundedu.org";

            if (usuarioRepository.existsByEmail(adminEmail)) {
                log.info("✅ Admin ya existe, no se crea de nuevo.");
                return;
            }

            Usuario admin = Usuario.builder()
                    .nombre("Irina")
                    .email(adminEmail)
                    .password(passwordEncoder.encode("t62$n60KU_"))
                    .rol(Rol.ADMIN)
                    .activo(true)
                    .build();

            usuarioRepository.save(admin);
            log.info("🌱 Usuario ADMIN creado: {}", adminEmail);
        };
    }
}
