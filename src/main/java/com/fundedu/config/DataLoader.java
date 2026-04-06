package com.fundedu.config;

import com.fundedu.entity.Rol;
import com.fundedu.entity.Usuario;
import com.fundedu.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.admin.nombre}")
    private String adminNombre;

    @Bean
    public CommandLineRunner seedAdminUser() {
        return args -> {
            if (usuarioRepository.existsByEmail(adminEmail)) {
                log.info("✅ Admin ya existe, no se crea de nuevo.");
                return;
            }

            Usuario admin = Usuario.builder()
                    .nombre(adminNombre)
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .rol(Rol.ADMIN)
                    .activo(true)
                    .build();

            usuarioRepository.save(admin);
            log.info("🌱 Usuario ADMIN creado: {}", adminEmail);
            // ⚠️ Nunca loguees adminPassword aquí
        };
    }
}