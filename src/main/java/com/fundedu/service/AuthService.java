package com.fundedu.service;

import com.fundedu.dto.AuthResponseDTO;
import com.fundedu.dto.LoginDTO;
import com.fundedu.dto.RegistroUsuarioDTO;
import com.fundedu.dto.UsuarioResponseDTO;
import com.fundedu.entity.Rol;
import com.fundedu.entity.Usuario;
import com.fundedu.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public UsuarioResponseDTO registrar(RegistroUsuarioDTO registroDTO) {
        log.info("Registrando nuevo usuario: {}", registroDTO.getEmail());

        // 🔒 Doble validación: Spring Security ya bloquea en el filtro,
        // pero por si acaso se llama este método desde otro lado
        if (Rol.ADMIN.equals(registroDTO.getRol())) {
            throw new UnauthorizedException("No puedes registrarte con este rol");
        }

        return usuarioService.registrarUsuario(registroDTO);
    }

    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginDTO loginDTO) {
        log.info("Intentando login para usuario: {}", loginDTO.getEmail());

        Usuario usuario = usuarioService.obtenerUsuarioEntityPorEmail(loginDTO.getEmail());

        if (!usuario.getActivo()) {
            throw new UnauthorizedException("Usuario inactivo");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), usuario.getPassword())) {
            throw new UnauthorizedException("Credenciales inválidas");
        }

        String token = jwtService.generateToken(usuario);
        log.info("Login exitoso para usuario: {}", loginDTO.getEmail());

        return AuthResponseDTO.builder()
                .token(token)
                .tipo("Bearer")
                .usuarioId(usuario.getId())
                .nombre(usuario.getNombre())
                .email(usuario.getEmail())
                .rol(usuario.getRol())
                .fotoUrl(usuario.getFotoUrl())
                .build();
    }
}