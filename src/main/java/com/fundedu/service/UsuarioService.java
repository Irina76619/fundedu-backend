package com.fundedu.service;

import com.fundedu.dto.*;
import com.fundedu.entity.Rol;
import com.fundedu.entity.Usuario;
import com.fundedu.exception.BusinessException;
import com.fundedu.exception.ResourceNotFoundException;
import com.fundedu.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponseDTO registrarUsuario(RegistroUsuarioDTO registroDTO) {
        log.info("Registrando nuevo usuario: {}", registroDTO.getEmail());

        // 👇 Buscar si existe (activo o inactivo)
        Optional<Usuario> existente = usuarioRepository.findByEmail(registroDTO.getEmail());

        if (existente.isPresent()) {
            Usuario usuario = existente.get();

            if (usuario.getActivo()) {
                // Email activo — error real
                throw new BusinessException("El email ya está registrado: " + registroDTO.getEmail());
            }

            // Usuario inactivo — reactivar y actualizar
            usuario.setNombre(registroDTO.getNombre());
            usuario.setPassword(passwordEncoder.encode(registroDTO.getPassword()));
            usuario.setRol(registroDTO.getRol());
            usuario.setActivo(true);
            if (registroDTO.getFotoUrl() != null) {
                usuario.setFotoUrl(registroDTO.getFotoUrl());
            }

            Usuario actualizado = usuarioRepository.save(usuario);
            log.info("Usuario reactivado con ID: {}", actualizado.getId());
            return convertirAUsuarioResponse(actualizado);
        }

        // Usuario nuevo — flujo normal sin cambios
        Usuario usuario = Usuario.builder()
                .nombre(registroDTO.getNombre())
                .email(registroDTO.getEmail())
                .password(passwordEncoder.encode(registroDTO.getPassword()))
                .rol(registroDTO.getRol())
                .fotoUrl(registroDTO.getFotoUrl())
                .activo(true)
                .build();

        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        log.info("Usuario registrado exitosamente con ID: {}", usuarioGuardado.getId());
        return convertirAUsuarioResponse(usuarioGuardado);
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO obtenerUsuarioPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));
        return convertirAUsuarioResponse(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO obtenerUsuarioPorEmail(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "email", email));
        return convertirAUsuarioResponse(usuario);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> obtenerTodosLosUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(this::convertirAUsuarioResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> obtenerUsuariosActivos() {
        return usuarioRepository.findByActivoTrue().stream()
                .map(this::convertirAUsuarioResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> obtenerUsuariosPorRol(Rol rol) {
        return usuarioRepository.findActivosByRol(rol).stream()
                .map(this::convertirAUsuarioResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public UsuarioResponseDTO actualizarUsuario(Long id, ActualizarUsuarioDTO actualizarDTO) {
        log.info("Actualizando usuario con ID: {}", id);

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));

        // Actualizar solo los campos proporcionados
        if (actualizarDTO.getNombre() != null) {
            usuario.setNombre(actualizarDTO.getNombre());
        }

        if (actualizarDTO.getEmail() != null && !actualizarDTO.getEmail().equals(usuario.getEmail())) {
            if (usuarioRepository.existsByEmail(actualizarDTO.getEmail())) {
                throw new BusinessException("El email ya está en uso: " + actualizarDTO.getEmail());
            }
            usuario.setEmail(actualizarDTO.getEmail());
        }

        if (actualizarDTO.getRol() != null) {
            usuario.setRol(actualizarDTO.getRol());
        }

        if (actualizarDTO.getFotoUrl() != null) {
            usuario.setFotoUrl(actualizarDTO.getFotoUrl());
        }

        if (actualizarDTO.getActivo() != null) {
            usuario.setActivo(actualizarDTO.getActivo());
        }

        if (actualizarDTO.getPassword() != null && !actualizarDTO.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(actualizarDTO.getPassword()));
        }

        Usuario usuarioActualizado = usuarioRepository.save(usuario);
        log.info("Usuario actualizado exitosamente: {}", id);

        return convertirAUsuarioResponse(usuarioActualizado);
    }

    @Transactional
    public void eliminarUsuario(Long id) {
        log.info("Eliminando usuario con ID: {}", id);

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));

        // Soft delete - solo desactivar el usuario
        usuario.setActivo(false);
        usuarioRepository.save(usuario);

        log.info("Usuario desactivado exitosamente: {}", id);
    }

    @Transactional
    public void eliminarUsuarioPermanente(Long id) {
        log.info("Eliminando permanentemente usuario con ID: {}", id);

        if (!usuarioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Usuario", "id", id);
        }

        usuarioRepository.deleteById(id);
        log.info("Usuario eliminado permanentemente: {}", id);
    }

    @Transactional(readOnly = true)
    public Usuario obtenerUsuarioEntityPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));
    }

    @Transactional(readOnly = true)
    public Usuario obtenerUsuarioEntityPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "email", email));
    }

    // Método auxiliar para convertir Usuario a UsuarioResponseDTO
    private UsuarioResponseDTO convertirAUsuarioResponse(Usuario usuario) {
        return UsuarioResponseDTO.builder()
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .email(usuario.getEmail())
                .rol(usuario.getRol())
                .fotoUrl(usuario.getFotoUrl())
                .activo(usuario.getActivo())
                .createdAt(usuario.getCreatedAt())
                .updatedAt(usuario.getUpdatedAt())
                .cantidadProyectos(usuario.getProyectos().size())
                .build();
    }
}