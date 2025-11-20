package com.example.cokito.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO para representar cursos agrupados por área académica (RF03)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CursosAgrupadosPorAreaResponse {
    private Long areaId;
    private String areaNombre;
    private String areaDescripcion;
    private Integer areaOrden;
    private List<CursoResponse> cursos;
    private Integer totalCursos;
}

