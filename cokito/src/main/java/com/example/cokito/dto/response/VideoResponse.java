package com.example.cokito.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoResponse {
    private Long id;
    private Long cursoId;
    private String titulo;
    private String descripcion;
    private String urlYoutube;
    private String videoIdYoutube;
    private String duracion;
    private Integer orden;
    private String estado;
}

