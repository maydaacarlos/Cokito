package com.example.cokito.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgregarEstudianteCursoRequest {
    
    @NotNull(message = "El ID del estudiante es obligatorio")
    private Long estudianteId;
    
    @NotNull(message = "El ID del curso es obligatorio")
    private Long cursoId;
    
    // Matrícula opcional - si no se proporciona, se buscará o creará automáticamente
    private Long matriculaId;
    
    private BigDecimal progreso;
    
    private BigDecimal calificacionFinal;
    
    private String estado;
}

