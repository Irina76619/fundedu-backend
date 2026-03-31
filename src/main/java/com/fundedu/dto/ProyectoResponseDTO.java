package com.fundedu.dto;
import com.fundedu.entity.EstadoProyecto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProyectoResponseDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private EstadoProyecto estado;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Long creadoPor;
    private String creadoPorNombre;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<MiembroSimpleDTO> miembros;
    private Integer cantidadComentarios;
}