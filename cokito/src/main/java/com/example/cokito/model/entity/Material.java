package com.example.cokito.model.entity;

import com.example.cokito.model.audit.Auditable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "material")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Material extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_material")
    @SequenceGenerator(name = "seq_material", sequenceName = "seq_material", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    @Column(name = "nombre_material", nullable = false, length = 255)
    private String nombreMaterial;

    @Column(name = "tipo", nullable = false, length = 50)
    private String tipo = "documento";

    @Column(name = "descripcion", columnDefinition = "CLOB")
    private String descripcion;

    @Column(name = "path_material", nullable = false, length = 500)
    private String pathMaterial;

    @Column(name = "orden", nullable = false, length = 10)
    private String orden;

    @Column(name = "es_publico", nullable = false)
    private Integer esPublico = 1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subido_por")
    private Trabajador subidoPor;
}

