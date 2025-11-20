package com.example.cokito.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecursosCursoResponse {
    private Long cursoId;
    private String cursoNombre;
    private List<MaterialResponse> materiales;
    private List<VideoResponse> videos;
    private List<EvaluacionResponse> evaluaciones;
    private List<SesionResponse> sesiones;
    private List<RecursoResponse> recursos;
    private Integer totalMateriales;
    private Integer totalVideos;
    private Integer totalEvaluaciones;
    private Integer totalSesiones;
    private Integer totalRecursos;
}

