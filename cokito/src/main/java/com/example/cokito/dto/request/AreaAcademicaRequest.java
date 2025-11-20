package com.example.cokito.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AreaAcademicaRequest {
    
    @NotBlank(message = "El nombre del área académica es obligatorio")
    private String nombre;
    
    private String descripcion;
    
    @NotNull(message = "El ID del ciclo es obligatorio")
    private Long cicloId;
    
    private Integer orden = 1;
}

