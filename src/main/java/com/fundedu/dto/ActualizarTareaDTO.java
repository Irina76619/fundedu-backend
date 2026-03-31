package com.fundedu.dto;

import com.fundedu.entity.EstadoTarea;
import com.fundedu.entity.Prioridad;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActualizarTareaDTO {

    @Size(min = 3, max = 200, message = "El título debe tener entre 3 y 200 caracteres")
    private String titulo;

    @Size(max = 1000, message = "La descripción no puede exceder 1000 caracteres")
    private String descripcion;

    private EstadoTarea estado;

    private Prioridad prioridad;

    private LocalDate fechaLimite;

    private Long asignadoAId;
}