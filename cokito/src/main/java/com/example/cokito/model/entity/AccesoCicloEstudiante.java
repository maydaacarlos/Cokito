package com.example.cokito.model.entity;

import com.example.cokito.model.audit.Auditable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "acceso_ciclo_estudiante", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"estudiante_id", "ciclo_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AccesoCicloEstudiante extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_acceso_ciclo_estudiante")
    @SequenceGenerator(name = "seq_acceso_ciclo_estudiante", sequenceName = "seq_acceso_ciclo_estudiante", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Estudiante estudiante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ciclo_id", nullable = false)
    private Ciclo ciclo;

    @Column(name = "acceso_habilitado")
    private Boolean accesoHabilitado = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "habilitado_por", nullable = false)
    private Trabajador habilitadoPor;

    @Column(name = "fecha_habilitacion")
    private LocalDate fechaHabilitacion;

    @Column(name = "motivo", length = 500)
    private String motivo;
}

