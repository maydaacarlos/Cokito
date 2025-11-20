package com.example.cokito.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SesionResponse {
    private Long id;
    private Long cursoId;
    private String nombre;
    private String descripcion;
    private LocalDate fechaProgramada;
    private LocalDateTime horaInicio;
    private LocalDateTime horaFin;
    private Integer orden;
    private String estado;
    private String contenido;
}

