package com.fundedu.service;

import com.fundedu.dto.ComentarioResponseDTO;
import com.fundedu.dto.CrearComentarioDTO;
import com.fundedu.entity.Comentario;
import com.fundedu.entity.Proyecto;
import com.fundedu.entity.Usuario;
import com.fundedu.exception.ResourceNotFoundException;
import com.fundedu.repository.ComentarioRepository;
import com.fundedu.repository.ProyectoRepository;
import com.fundedu.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final ProyectoRepository proyectoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public ComentarioResponseDTO crearComentario(CrearComentarioDTO crearDTO, Long usuarioId) {
        log.info("Creando comentario para proyecto {} por usuario {}",
                crearDTO.getProyectoId(), usuarioId);

        Proyecto proyecto = proyectoRepository.findById(crearDTO.getProyectoId())
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto", "id", crearDTO.getProyectoId()));

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", usuarioId));

        Comentario comentario = Comentario.builder()
                .proyecto(proyecto)
                .usuario(usuario)
                .contenido(crearDTO.getContenido())
                .build();

        Comentario comentarioGuardado = comentarioRepository.save(comentario);
        log.info("Comentario creado exitosamente con ID: {}", comentarioGuardado.getId());

        return convertirAComentarioResponse(comentarioGuardado);
    }

    @Transactional(readOnly = true)
    public ComentarioResponseDTO obtenerComentarioPorId(Long id) {
        Comentario comentario = comentarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comentario", "id", id));
        return convertirAComentarioResponse(comentario);
    }

    @Transactional(readOnly = true)
    public List<ComentarioResponseDTO> obtenerComentariosPorProyecto(Long proyectoId) {
        return comentarioRepository.findByProyectoIdOrderByCreatedAtDesc(proyectoId).stream()
                .map(this::convertirAComentarioResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ComentarioResponseDTO> obtenerComentariosPorUsuario(Long usuarioId) {
        return comentarioRepository.findByUsuarioId(usuarioId).stream()
                .map(this::convertirAComentarioResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void eliminarComentario(Long id) {
        log.info("Eliminando comentario con ID: {}", id);

        if (!comentarioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Comentario", "id", id);
        }

        comentarioRepository.deleteById(id);
        log.info("Comentario eliminado exitosamente: {}", id);
    }

    // Método auxiliar para convertir Comentario a ComentarioResponseDTO
    private ComentarioResponseDTO convertirAComentarioResponse(Comentario comentario) {
        return ComentarioResponseDTO.builder()
                .id(comentario.getId())
                .proyectoId(comentario.getProyecto().getId())
                .proyectoNombre(comentario.getProyecto().getNombre())
                .usuarioId(comentario.getUsuario().getId())
                .usuarioNombre(comentario.getUsuario().getNombre())
                .usuarioFotoUrl(comentario.getUsuario().getFotoUrl())
                .contenido(comentario.getContenido())
                .createdAt(comentario.getCreatedAt())
                .build();
    }
}
