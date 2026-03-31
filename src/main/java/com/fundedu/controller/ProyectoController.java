package com.fundedu.controller;

import com.fundedu.dto.ActualizarProyectoDTO;
import com.fundedu.dto.CrearProyectoDTO;
import com.fundedu.dto.ProyectoResponseDTO;
import com.fundedu.entity.EstadoProyecto;
import com.fundedu.entity.Usuario;
import com.fundedu.service.ProyectoService;
import com.fundedu.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proyectos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProyectoController {

    private final ProyectoService proyectoService;
    private final UsuarioService usuarioService;

    /**
     * Obtiene el usuario autenticado desde el token JWT
     */
    private Usuario getUsuarioAutenticado() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarioService.obtenerUsuarioEntityPorEmail(email);
    }

    // Crear proyecto (solo ADMIN) — creador viene del JWT
    @PostMapping
    public ResponseEntity<ProyectoResponseDTO> crearProyecto(
            @Valid @RequestBody CrearProyectoDTO crearDTO) {
        Long usuarioIdCreador = getUsuarioAutenticado().getId();
        ProyectoResponseDTO proyecto = proyectoService.crearProyecto(crearDTO, usuarioIdCreador);
        return new ResponseEntity<>(proyecto, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ProyectoResponseDTO>> obtenerTodosLosProyectos() {
        return ResponseEntity.ok(proyectoService.obtenerTodosLosProyectos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProyectoResponseDTO> obtenerProyectoPorId(@PathVariable Long id) {
        return ResponseEntity.ok(proyectoService.obtenerProyectoPorId(id));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<ProyectoResponseDTO>> obtenerProyectosPorEstado(
            @PathVariable EstadoProyecto estado) {
        return ResponseEntity.ok(proyectoService.obtenerProyectosPorEstado(estado));
    }

    // Proyectos creados por el usuario autenticado
    @GetMapping("/mis-proyectos")
    public ResponseEntity<List<ProyectoResponseDTO>> obtenerMisProyectos() {
        Long usuarioId = getUsuarioAutenticado().getId();
        return ResponseEntity.ok(proyectoService.obtenerProyectosPorCreador(usuarioId));
    }

    @GetMapping("/creador/{usuarioId}")
    public ResponseEntity<List<ProyectoResponseDTO>> obtenerProyectosPorCreador(
            @PathVariable Long usuarioId) {
        return ResponseEntity.ok(proyectoService.obtenerProyectosPorCreador(usuarioId));
    }

    @GetMapping("/miembro/{usuarioId}")
    public ResponseEntity<List<ProyectoResponseDTO>> obtenerProyectosPorMiembro(
            @PathVariable Long usuarioId) {
        return ResponseEntity.ok(proyectoService.obtenerProyectosPorMiembro(usuarioId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProyectoResponseDTO> actualizarProyecto(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarProyectoDTO actualizarDTO) {
        return ResponseEntity.ok(proyectoService.actualizarProyecto(id, actualizarDTO));
    }

    @PostMapping("/{proyectoId}/miembros/{usuarioId}")
    public ResponseEntity<Void> agregarMiembro(
            @PathVariable Long proyectoId,
            @PathVariable Long usuarioId) {
        proyectoService.agregarMiembroAProyecto(proyectoId, usuarioId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{proyectoId}/miembros/{usuarioId}")
    public ResponseEntity<Void> removerMiembro(
            @PathVariable Long proyectoId,
            @PathVariable Long usuarioId) {
        proyectoService.removerMiembroDeProyecto(proyectoId, usuarioId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProyecto(@PathVariable Long id) {
        proyectoService.eliminarProyecto(id);
        return ResponseEntity.noContent().build();
    }
}