package com.example.cokito.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaterialResponse {
    private Long id;
    private Long cursoId;
    private String nombreMaterial;
    private String tipo;
    private String descripcion;
    private String pathMaterial;
    private String orden;
    private Integer esPublico;
    private Long subidoPorId;
    private String subidoPorNombre;
}

