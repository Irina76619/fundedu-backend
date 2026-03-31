package com.fundedu.dto;

import com.fundedu.entity.AreaFuncional;
import com.fundedu.entity.EstadoTarea;
import com.fundedu.entity.Prioridad;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TareaResponseDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private Long proyectoId;
    private String proyectoNombre;
    private AreaFuncional area;
    private Long asignadoAId;
    private String asignadoANombre;
    private String asignadoAEmail;
    private EstadoTarea estado;
    private Prioridad prioridad;
    private LocalDate fechaLimite;
    private Long creadoPorId;
    private String creadoPorNombre;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}