package com.fundedu.dto;

import com.fundedu.entity.Rol;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MiembroSimpleDTO {
    private Long id;
    private String nombre;
    private String email;
    private Rol rol;
    private String fotoUrl;
}