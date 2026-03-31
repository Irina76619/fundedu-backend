package com.fundedu.service;

import com.fundedu.dto.*;
import com.fundedu.entity.EstadoProyecto;
import com.fundedu.entity.Proyecto;
import com.fundedu.entity.Usuario;
import com.fundedu.exception.BusinessException;
import com.fundedu.exception.ResourceNotFoundException;
import com.fundedu.repository.ProyectoRepository;
import com.fundedu.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProyectoService {

    private final ProyectoRepository proyectoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public ProyectoResponseDTO crearProyecto(CrearProyectoDTO crearDTO, Long usuarioIdCreador) {
        log.info("Creando nuevo proyecto: {}", crearDTO.getNombre());

        if (crearDTO.getFechaInicio() != null && crearDTO.getFechaFin() != null) {
            if (crearDTO.getFechaFin().isBefore(crearDTO.getFechaInicio())) {
                throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio");
            }
        }

        Proyecto proyecto = Proyecto.builder()
                .nombre(crearDTO.getNombre())
                .descripcion(crearDTO.getDescripcion())
                .estado(crearDTO.getEstado() != null ? crearDTO.getEstado() : EstadoProyecto.PENDIENTE)
                .fechaInicio(crearDTO.getFechaInicio())
                .fechaFin(crearDTO.getFechaFin())
                .creadoPor(usuarioIdCreador)
                .build();

        if (crearDTO.getMiembrosIds() != null && !crearDTO.getMiembrosIds().isEmpty()) {
            Set<Usuario> miembros = new HashSet<>();
            for (Long miembroId : crearDTO.getMiembrosIds()) {
                Usuario miembro = usuarioRepository.findById(miembroId)
                        .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", miembroId));
                miembros.add(miembro);
            }
            proyecto.setMiembros(miembros);
        }

        Proyecto proyectoGuardado = proyectoRepository.save(proyecto);
        log.info("Proyecto creado exitosamente con ID: {}", proyectoGuardado.getId());
        return convertirAProyectoResponse(proyectoGuardado);
    }

    @Transactional(readOnly = true)
    public ProyectoResponseDTO obtenerProyectoPorId(Long id) {
        Proyecto proyecto = proyectoRepository.findByIdWithMiembros(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto", "id", id));
        return convertirAProyectoResponse(proyecto);
    }

    @Transactional(readOnly = true)
    public List<ProyectoResponseDTO> obtenerTodosLosProyectos() {
        return proyectoRepository.findAll().stream()
                .map(this::convertirAProyectoResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProyectoResponseDTO> obtenerProyectosPorEstado(EstadoProyecto estado) {
        return proyectoRepository.findByEstado(estado).stream()
                .map(this::convertirAProyectoResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProyectoResponseDTO> obtenerProyectosPorCreador(Long usuarioId) {
        return proyectoRepository.findByCreadoPor(usuarioId).stream()
                .map(this::convertirAProyectoResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProyectoResponseDTO> obtenerProyectosPorMiembro(Long usuarioId) {
        return proyectoRepository.findProyectosByMiembroId(usuarioId).stream()
                .map(this::convertirAProyectoResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProyectoResponseDTO actualizarProyecto(Long id, ActualizarProyectoDTO actualizarDTO) {
        log.info("Actualizando proyecto con ID: {}", id);

        Proyecto proyecto = proyectoRepository.findByIdWithMiembros(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto", "id", id));

        if (actualizarDTO.getNombre() != null)      proyecto.setNombre(actualizarDTO.getNombre());
        if (actualizarDTO.getDescripcion() != null) proyecto.setDescripcion(actualizarDTO.getDescripcion());
        if (actualizarDTO.getEstado() != null)      proyecto.setEstado(actualizarDTO.getEstado());
        if (actualizarDTO.getFechaInicio() != null) proyecto.setFechaInicio(actualizarDTO.getFechaInicio());
        if (actualizarDTO.getFechaFin() != null)    proyecto.setFechaFin(actualizarDTO.getFechaFin());

        if (proyecto.getFechaInicio() != null && proyecto.getFechaFin() != null) {
            if (proyecto.getFechaFin().isBefore(proyecto.getFechaInicio())) {
                throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio");
            }
        }

        if (actualizarDTO.getMiembrosIds() != null) {
            proyecto.getMiembros().clear();
            for (Long miembroId : actualizarDTO.getMiembrosIds()) {
                Usuario miembro = usuarioRepository.findById(miembroId)
                        .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", miembroId));
                proyecto.agregarMiembro(miembro);
            }
        }

        Proyecto proyectoActualizado = proyectoRepository.save(proyecto);
        log.info("Proyecto actualizado exitosamente: {}", id);
        return convertirAProyectoResponse(proyectoActualizado);
    }

    @Transactional
    public void agregarMiembroAProyecto(Long proyectoId, Long usuarioId) {
        Proyecto proyecto = proyectoRepository.findByIdWithMiembros(proyectoId)
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto", "id", proyectoId));
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", usuarioId));
        if (proyecto.getMiembros().contains(usuario)) {
            throw new BusinessException("El usuario ya está asignado a este proyecto");
        }
        proyecto.agregarMiembro(usuario);
        proyectoRepository.save(proyecto);
    }

    @Transactional
    public void removerMiembroDeProyecto(Long proyectoId, Long usuarioId) {
        Proyecto proyecto = proyectoRepository.findByIdWithMiembros(proyectoId)
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto", "id", proyectoId));
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", usuarioId));
        if (!proyecto.getMiembros().contains(usuario)) {
            throw new BusinessException("El usuario no está asignado a este proyecto");
        }
        proyecto.removerMiembro(usuario);
        proyectoRepository.save(proyecto);
    }

    @Transactional
    public void eliminarProyecto(Long id) {
        log.info("Eliminando proyecto con ID: {}", id);

        // Cargar con miembros para poder limpiar la tabla ManyToMany
        Proyecto proyecto = proyectoRepository.findByIdWithMiembros(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto", "id", id));

        // ← FIX: desvincular miembros ANTES de borrar
        // Sin esto, la FK en la tabla join (proyecto_usuarios) bloquea el DELETE
        for (Usuario miembro : new HashSet<>(proyecto.getMiembros())) {
            proyecto.removerMiembro(miembro);
        }
        proyectoRepository.save(proyecto); // flush de la desvinculación

        // Ahora sí borra el proyecto — Cascade ALL elimina tareas y comentarios
        proyectoRepository.delete(proyecto);
        log.info("Proyecto y sus tareas eliminados exitosamente: {}", id);
    }

    private ProyectoResponseDTO convertirAProyectoResponse(Proyecto proyecto) {
        String creadoPorNombre = null;
        try {
            Usuario creador = usuarioRepository.findById(proyecto.getCreadoPor()).orElse(null);
            if (creador != null) creadoPorNombre = creador.getNombre();
        } catch (Exception e) {
            log.warn("No se pudo obtener el nombre del creador para el proyecto {}", proyecto.getId());
        }

        List<MiembroSimpleDTO> miembrosDTO = proyecto.getMiembros().stream()
                .map(miembro -> MiembroSimpleDTO.builder()
                        .id(miembro.getId())
                        .nombre(miembro.getNombre())
                        .email(miembro.getEmail())
                        .rol(miembro.getRol())
                        .fotoUrl(miembro.getFotoUrl())
                        .build())
                .collect(Collectors.toList());

        return ProyectoResponseDTO.builder()
                .id(proyecto.getId())
                .nombre(proyecto.getNombre())
                .descripcion(proyecto.getDescripcion())
                .estado(proyecto.getEstado())
                .fechaInicio(proyecto.getFechaInicio())
                .fechaFin(proyecto.getFechaFin())
                .creadoPor(proyecto.getCreadoPor())
                .creadoPorNombre(creadoPorNombre)
                .createdAt(proyecto.getCreatedAt())
                .updatedAt(proyecto.getUpdatedAt())
                .miembros(miembrosDTO)
                .cantidadComentarios(proyecto.getComentarios().size())
                .build();
    }
}