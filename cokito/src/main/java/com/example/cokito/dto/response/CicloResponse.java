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
public class CicloResponse {
    private Long id;
    private String nombreArea;
    private String descripcion;
    private String nivelComplejidad;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String estado;
}

