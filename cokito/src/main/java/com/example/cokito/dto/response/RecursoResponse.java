package com.example.cokito.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecursoResponse {
    private Long id;
    private Long cursoId;
    private String nombre;
    private String tipo;
    private String url;
    private String descripcion;
    private Long subidoPorId;
    private String subidoPorNombre;
}

