package com.fundedu.service;
import com.fundedu.dto.ActualizarTareaDTO;
import com.fundedu.dto.CrearTareaDTO;
import com.fundedu.dto.TareaResponseDTO;
import com.fundedu.entity.*;
import com.fundedu.exception.BusinessException;
import com.fundedu.exception.ResourceNotFoundException;
import com.fundedu.exception.UnauthorizedException;
import com.fundedu.repository.ProyectoRepository;
import com.fundedu.repository.TareaRepository;
import com.fundedu.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TareaService {

    private final TareaRepository tareaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProyectoRepository proyectoRepository;

    /**
     * Crear una nueva tarea (solo ADMIN)
     */
    @Transactional
    public TareaResponseDTO crearTarea(CrearTareaDTO crearDTO, Long usuarioIdCreador) {
        log.info("Creando nueva tarea: {}", crearDTO.getTitulo());

        // Validar que el usuario creador sea ADMIN
        Usuario creador = usuarioRepository.findById(usuarioIdCreador)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", usuarioIdCreador));

        if (creador.getRol() != Rol.ADMIN) {
            throw new UnauthorizedException("Solo los administradores pueden crear tareas");
        }

        // Validar que el proyecto existe
        Proyecto proyecto = proyectoRepository.findById(crearDTO.getProyectoId())
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto", "id", crearDTO.getProyectoId()));

        // Validar que el usuario asignado existe
        Usuario asignadoA = usuarioRepository.findById(crearDTO.getAsignadoAId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", crearDTO.getAsignadoAId()));

        // Validar que la fecha límite no sea en el pasado
        if (crearDTO.getFechaLimite().isBefore(LocalDate.now())) {
            throw new BusinessException("La fecha límite no puede ser anterior a hoy");
        }

        // Crear la tarea
        Tarea tarea = Tarea.builder()
                .titulo(crearDTO.getTitulo())
                .descripcion(crearDTO.getDescripcion())
                .proyecto(proyecto)
                .area(crearDTO.getArea())
                .asignadoA(asignadoA)
                .estado(crearDTO.getEstado() != null ? crearDTO.getEstado() : EstadoTarea.PLANIFICACION)
                .prioridad(crearDTO.getPrioridad())
                .fechaLimite(crearDTO.getFechaLimite())
                .creadoPor(creador)
                .build();

        Tarea tareaGuardada = tareaRepository.save(tarea);
        log.info("Tarea creada exitosamente con ID: {}", tareaGuardada.getId());

        return convertirATareaResponse(tareaGuardada);
    }

    /**
     * Obtener tarea por ID
     */
    @Transactional(readOnly = true)
    public TareaResponseDTO obtenerTareaPorId(Long id) {
        Tarea tarea = tareaRepository.findByIdWithRelations(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea", "id", id));
        return convertirATareaResponse(tarea);
    }

    /**
     * Obtener tareas asignadas a un usuario (para MIEMBRO)
     * Opcionalmente filtradas por proyecto
     */
    @Transactional(readOnly = true)
    public List<TareaResponseDTO> obtenerMisTareas(Long usuarioId, Long proyectoId) {
        log.info("Obteniendo tareas para usuario: {}, proyecto: {}", usuarioId, proyectoId);

        List<Tarea> tareas;

        if (proyectoId != null) {
            // Filtrar por proyecto
            tareas = tareaRepository.findByAsignadoAIdAndProyectoIdOrderByFechaLimiteAsc(usuarioId, proyectoId);
        } else {
            // Todas las tareas del usuario
            tareas = tareaRepository.findByAsignadoAIdOrderByFechaLimiteAsc(usuarioId);
        }

        return tareas.stream()
                .map(this::convertirATareaResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtener todas las tareas (solo ADMIN)
     */
    @Transactional(readOnly = true)
    public List<TareaResponseDTO> obtenerTodasLasTareas(Long usuarioId) {
        log.info("Obteniendo todas las tareas - Usuario: {}", usuarioId);

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", usuarioId));

        if (usuario.getRol() != Rol.ADMIN) {
            throw new UnauthorizedException("Solo los administradores pueden ver todas las tareas");
        }

        return tareaRepository.findAll().stream()
                .map(this::convertirATareaResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtener tareas por proyecto
     */
    @Transactional(readOnly = true)
    public List<TareaResponseDTO> obtenerTareasPorProyecto(Long proyectoId) {
        if (!proyectoRepository.existsById(proyectoId)) {
            throw new ResourceNotFoundException("Proyecto", "id", proyectoId);
        }

        return tareaRepository.findByProyectoIdOrderByFechaLimiteAsc(proyectoId).stream()
                .map(this::convertirATareaResponse)
                .collect(Collectors.toList());
    }

    /**
     * Actualizar tarea
     * ADMIN puede actualizar cualquier tarea
     * MIEMBRO solo puede actualizar sus propias tareas
     */
    @Transactional
    public TareaResponseDTO actualizarTarea(Long tareaId, ActualizarTareaDTO actualizarDTO, Long usuarioId) {
        log.info("Actualizando tarea con ID: {}", tareaId);

        Tarea tarea = tareaRepository.findByIdWithRelations(tareaId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea", "id", tareaId));

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", usuarioId));

        // Validar permisos: ADMIN puede cambiar cualquier tarea, MIEMBRO solo las suyas
        if (usuario.getRol() != Rol.ADMIN && !tarea.getAsignadoA().getId().equals(usuarioId)) {
            throw new UnauthorizedException("No tienes permiso para modificar esta tarea");
        }

        // Actualizar campos si se proporcionaron
        if (actualizarDTO.getTitulo() != null) {
            tarea.setTitulo(actualizarDTO.getTitulo());
        }

        if (actualizarDTO.getDescripcion() != null) {
            tarea.setDescripcion(actualizarDTO.getDescripcion());
        }

        if (actualizarDTO.getEstado() != null) {
            tarea.setEstado(actualizarDTO.getEstado());
        }

        if (actualizarDTO.getPrioridad() != null) {
            tarea.setPrioridad(actualizarDTO.getPrioridad());
        }

        if (actualizarDTO.getFechaLimite() != null) {
            if (actualizarDTO.getFechaLimite().isBefore(LocalDate.now())) {
                throw new BusinessException("La fecha límite no puede ser anterior a hoy");
            }
            tarea.setFechaLimite(actualizarDTO.getFechaLimite());
        }

        // Solo ADMIN puede reasignar tareas
        if (actualizarDTO.getAsignadoAId() != null && usuario.getRol() == Rol.ADMIN) {
            Usuario nuevoAsignado = usuarioRepository.findById(actualizarDTO.getAsignadoAId())
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", actualizarDTO.getAsignadoAId()));
            tarea.setAsignadoA(nuevoAsignado);
        }

        Tarea tareaActualizada = tareaRepository.save(tarea);
        log.info("Tarea actualizada exitosamente: {}", tareaId);

        return convertirATareaResponse(tareaActualizada);
    }

    /**
     * Eliminar tarea (solo ADMIN)
     */
    @Transactional
    public void eliminarTarea(Long tareaId, Long usuarioId) {
        log.info("Eliminando tarea con ID: {}", tareaId);

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", usuarioId));

        if (usuario.getRol() != Rol.ADMIN) {
            throw new UnauthorizedException("Solo los administradores pueden eliminar tareas");
        }

        if (!tareaRepository.existsById(tareaId)) {
            throw new ResourceNotFoundException("Tarea", "id", tareaId);
        }

        tareaRepository.deleteById(tareaId);
        log.info("Tarea eliminada exitosamente: {}", tareaId);
    }

    /**
     * Obtener tareas próximas a vencer (próximos 3 días)
     * Útil para dashboard y notificaciones
     */
    @Transactional(readOnly = true)
    public List<TareaResponseDTO> obtenerTareasProximasAVencer() {
        LocalDate fechaLimite = LocalDate.now().plusDays(3);
        return tareaRepository.findTareasProximasAVencer(fechaLimite).stream()
                .map(this::convertirATareaResponse)
                .collect(Collectors.toList());
    }

    /**
     * Convertir entidad Tarea a TareaResponseDTO
     */
    private TareaResponseDTO convertirATareaResponse(Tarea tarea) {
        return TareaResponseDTO.builder()
                .id(tarea.getId())
                .titulo(tarea.getTitulo())
                .descripcion(tarea.getDescripcion())
                .proyectoId(tarea.getProyecto().getId())
                .proyectoNombre(tarea.getProyecto().getNombre())
                .area(tarea.getArea())
                .asignadoAId(tarea.getAsignadoA().getId())
                .asignadoANombre(tarea.getAsignadoA().getNombre())
                .asignadoAEmail(tarea.getAsignadoA().getEmail())
                .estado(tarea.getEstado())
                .prioridad(tarea.getPrioridad())
                .fechaLimite(tarea.getFechaLimite())
                .creadoPorId(tarea.getCreadoPor() != null ? tarea.getCreadoPor().getId() : null)
                .creadoPorNombre(tarea.getCreadoPor() != null ? tarea.getCreadoPor().getNombre() : null)
                .createdAt(tarea.getCreatedAt())
                .updatedAt(tarea.getUpdatedAt())
                .build();
    }
}