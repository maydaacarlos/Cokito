package com.example.cokito.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CursoResponse {
    private Long id;
    private String nombre;
    private String descripcion;
    private String nivel;
    private String costo;
    private String duracion;
    private String modalidad;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String estado;
    private Long cicloId;
    private String cicloNombre;
    private Long docenteId;
    private String docenteNombre;
    private Long areaAcademicaId;
    private String areaAcademicaNombre;
}

