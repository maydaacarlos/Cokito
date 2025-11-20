package com.example.cokito.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstudianteRequest {
    
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    
    private String apellido;
    
    private LocalDate fechaNacimiento;
    
    private String dni;
    
    @Email(message = "El email debe ser válido")
    private String correo;
    
    private String telefono;
    
    private String estadoMatricula;
    
    private String idContra;
    
    private LocalDate fechaRegistro;
    
    private Long academiaId;
    
    @NotBlank(message = "El nombre de usuario es obligatorio")
    private String username;
    
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe ser válido")
    private String email;
    
    @NotBlank(message = "La contraseña es obligatoria")
    private String password;
}

