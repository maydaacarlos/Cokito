package com.example.cokito.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para solicitar habilitar o restringir acceso de un estudiante a un ciclo
 * RF02: Gestión de acceso diferenciado según rol
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccesoCicloEstudianteRequest {

    @NotNull(message = "El ID del estudiante es requerido")
    private Long estudianteId;

    @NotNull(message = "El ID del ciclo es requerido")
    private Long cicloId;

    @NotNull(message = "El estado de acceso es requerido")
    private Boolean accesoHabilitado;

    private String motivo;
}

