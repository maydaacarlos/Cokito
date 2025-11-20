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
public class EstudianteResponse {
    private Long id;
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;
    private String dni;
    private String correo;
    private String telefono;
    private String estadoMatricula;
    private String idContra;
    private LocalDate fechaRegistro;
    private Long academiaId;
    private String academiaNombre;
    private Long usuarioId;
    private String username;
    private String email;
}

