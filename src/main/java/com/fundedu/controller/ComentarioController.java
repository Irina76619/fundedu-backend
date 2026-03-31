package com.fundedu.controller;

import com.fundedu.dto.ComentarioResponseDTO;
import com.fundedu.dto.CrearComentarioDTO;
import com.fundedu.service.ComentarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comentarios")

@CrossOrigin(origins = "*")
public class ComentarioController {

    private final ComentarioService comentarioService;

    public ComentarioController(ComentarioService comentarioService) {
        this.comentarioService = comentarioService;
    }

    @PostMapping
    public ResponseEntity<ComentarioResponseDTO> crearComentario(
            @Valid @RequestBody CrearComentarioDTO crearDTO,
            @RequestParam Long usuarioId) {
        // En una implementación con JWT, el usuarioId se obtendría del token
        ComentarioResponseDTO comentario = comentarioService.crearComentario(crearDTO, usuarioId);
        return new ResponseEntity<>(comentario, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComentarioResponseDTO> obtenerComentarioPorId(@PathVariable Long id) {
        ComentarioResponseDTO comentario = comentarioService.obtenerComentarioPorId(id);
        return ResponseEntity.ok(comentario);
    }

    @GetMapping("/proyecto/{proyectoId}")
    public ResponseEntity<List<ComentarioResponseDTO>> obtenerComentariosPorProyecto(
            @PathVariable Long proyectoId) {
        List<ComentarioResponseDTO> comentarios =
                comentarioService.obtenerComentariosPorProyecto(proyectoId);
        return ResponseEntity.ok(comentarios);
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<ComentarioResponseDTO>> obtenerComentariosPorUsuario(
            @PathVariable Long usuarioId) {
        List<ComentarioResponseDTO> comentarios =
                comentarioService.obtenerComentariosPorUsuario(usuarioId);
        return ResponseEntity.ok(comentarios);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarComentario(@PathVariable Long id) {
        comentarioService.eliminarComentario(id);
        return ResponseEntity.noContent().build();
    }
}
