package com.example.cokito.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AreaAcademicaResponse {
    private Long id;
    private String nombre;
    private String descripcion;
    private Integer orden;
    private Long cicloId;
    private String cicloNombre;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

