package com.fundedu.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComentarioResponseDTO {
    private Long id;
    private Long proyectoId;
    private String proyectoNombre;
    private Long usuarioId;
    private String usuarioNombre;
    private String usuarioFotoUrl;
    private String contenido;
    private LocalDateTime createdAt;
}
