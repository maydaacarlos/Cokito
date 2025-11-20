package com.example.cokito.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocenteResponse {
    private Long id;
    private String nombre;
    private String correo;
    private String telefono;
    private String estado;
    private Long usuarioId;
    private String username;
    private String email;
}

