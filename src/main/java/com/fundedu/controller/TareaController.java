package com.fundedu.controller;

import com.fundedu.dto.ActualizarTareaDTO;
import com.fundedu.dto.CrearTareaDTO;
import com.fundedu.dto.TareaResponseDTO;
import com.fundedu.entity.Usuario;
import com.fundedu.service.TareaService;
import com.fundedu.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tareas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TareaController {

    private final TareaService tareaService;
    private final UsuarioService usuarioService;

    /**
     * Obtiene el usuario autenticado desde el token JWT
     */
    private Usuario getUsuarioAutenticado() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarioService.obtenerUsuarioEntityPorEmail(email);
    }

    // Crear tarea (solo ADMIN)
    @PostMapping
    public ResponseEntity<TareaResponseDTO> crearTarea(
            @Valid @RequestBody CrearTareaDTO crearDTO) {
        Long usuarioIdCreador = getUsuarioAutenticado().getId();
        TareaResponseDTO tareaCreada = tareaService.crearTarea(crearDTO, usuarioIdCreador);
        return new ResponseEntity<>(tareaCreada, HttpStatus.CREATED);
    }

    // Obtener tarea por ID
    @GetMapping("/{id}")
    public ResponseEntity<TareaResponseDTO> obtenerTareaPorId(@PathVariable Long id) {
        TareaResponseDTO tarea = tareaService.obtenerTareaPorId(id);
        return ResponseEntity.ok(tarea);
    }

    // Obtener mis tareas (MIEMBRO) — usuarioId viene del JWT
    @GetMapping("/mis-tareas")
    public ResponseEntity<List<TareaResponseDTO>> obtenerMisTareas(
            @RequestParam(required = false) Long proyectoId) {
        Long usuarioId = getUsuarioAutenticado().getId();
        List<TareaResponseDTO> tareas = tareaService.obtenerMisTareas(usuarioId, proyectoId);
        return ResponseEntity.ok(tareas);
    }

    // Obtener todas las tareas (solo ADMIN) — usuarioId viene del JWT
    @GetMapping
    public ResponseEntity<List<TareaResponseDTO>> obtenerTodasLasTareas() {
        Long usuarioId = getUsuarioAutenticado().getId();
        List<TareaResponseDTO> tareas = tareaService.obtenerTodasLasTareas(usuarioId);
        return ResponseEntity.ok(tareas);
    }

    // Obtener tareas por proyecto
    @GetMapping("/proyecto/{proyectoId}")
    public ResponseEntity<List<TareaResponseDTO>> obtenerTareasPorProyecto(
            @PathVariable Long proyectoId) {
        List<TareaResponseDTO> tareas = tareaService.obtenerTareasPorProyecto(proyectoId);
        return ResponseEntity.ok(tareas);
    }

    // Actualizar tarea — usuarioId viene del JWT
    @PutMapping("/{id}")
    public ResponseEntity<TareaResponseDTO> actualizarTarea(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarTareaDTO actualizarDTO) {
        Long usuarioId = getUsuarioAutenticado().getId();
        TareaResponseDTO tareaActualizada = tareaService.actualizarTarea(id, actualizarDTO, usuarioId);
        return ResponseEntity.ok(tareaActualizada);
    }

    // Actualizar solo el estado de una tarea
    @PatchMapping("/{id}/estado")
    public ResponseEntity<TareaResponseDTO> actualizarEstado(
            @PathVariable Long id,
            @RequestBody ActualizarTareaDTO actualizarDTO) {
        Long usuarioId = getUsuarioAutenticado().getId();
        TareaResponseDTO tareaActualizada = tareaService.actualizarTarea(id, actualizarDTO, usuarioId);
        return ResponseEntity.ok(tareaActualizada);}

    // Eliminar tarea (solo ADMIN) — usuarioId viene del JWT
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTarea(@PathVariable Long id) {
        Long usuarioId = getUsuarioAutenticado().getId();
        tareaService.eliminarTarea(id, usuarioId);
        return ResponseEntity.noContent().build();
    }

    // Tareas próximas a vencer
    @GetMapping("/proximas-a-vencer")
    public ResponseEntity<List<TareaResponseDTO>> obtenerTareasProximasAVencer() {
        List<TareaResponseDTO> tareas = tareaService.obtenerTareasProximasAVencer();
        return ResponseEntity.ok(tareas);
    }
}