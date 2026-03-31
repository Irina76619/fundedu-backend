package com.fundedu.dto;
import com.fundedu.entity.AreaFuncional;
import com.fundedu.entity.EstadoTarea;
import com.fundedu.entity.Prioridad;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrearTareaDTO {

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 3, max = 200, message = "El título debe tener entre 3 y 200 caracteres")
    private String titulo;

    @Size(max = 1000, message = "La descripción no puede exceder 1000 caracteres")
    private String descripcion;

    @NotNull(message = "El proyecto es obligatorio")
    private Long proyectoId;

    @NotNull(message = "El área es obligatoria")
    private AreaFuncional area;

    @NotNull(message = "Debe asignar la tarea a un usuario")
    private Long asignadoAId;

    private EstadoTarea estado; // Opcional, por defecto será PLANIFICACION

    @NotNull(message = "La prioridad es obligatoria")
    private Prioridad prioridad;

    @NotNull(message = "La fecha límite es obligatoria")
    private LocalDate fechaLimite;
}