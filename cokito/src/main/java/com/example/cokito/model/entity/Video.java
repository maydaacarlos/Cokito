package com.example.cokito.model.entity;

import com.example.cokito.model.audit.Auditable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "videos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Video extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_videos")
    @SequenceGenerator(name = "seq_videos", sequenceName = "seq_videos", allocationSize = 1)
    private Long id;

    @Column(name = "titulo", nullable = false, length = 255)
    private String titulo;

    @Column(name = "descripcion", columnDefinition = "CLOB")
    private String descripcion;

    @Column(name = "url_youtube", nullable = false, length = 500)
    private String urlYoutube;

    @Column(name = "video_id_youtube", nullable = false, length = 100)
    private String videoIdYoutube;

    @Column(name = "duracion", length = 50)
    private String duracion;

    @Column(name = "orden")
    private Integer orden = 1;

    @Column(name = "estado", nullable = false, length = 50)
    private String estado = "activo";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;
}

