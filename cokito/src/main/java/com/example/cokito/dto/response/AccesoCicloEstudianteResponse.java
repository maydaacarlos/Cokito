package com.example.cokito.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO de respuesta para el acceso de un estudiante a un ciclo
 * RF02: Gestión de acceso diferenciado según rol
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccesoCicloEstudianteResponse {

    private Long id;
    private Long estudianteId;
    private String estudianteNombre;
    private String estudianteApellido;
    private Long cicloId;
    private String cicloNombre;
    private Boolean accesoHabilitado;
    private Long habilitadoPorId;
    private String habilitadoPorNombre;
    private LocalDate fechaHabilitacion;
    private String motivo;
    private LocalDate createdAt;
    private LocalDate updatedAt;
}

