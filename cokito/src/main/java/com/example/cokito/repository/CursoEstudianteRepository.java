package com.example.cokito.repository;

import com.example.cokito.model.entity.CursoEstudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CursoEstudianteRepository extends JpaRepository<CursoEstudiante, Long> {
    List<CursoEstudiante> findByEstudianteId(Long estudianteId);
    List<CursoEstudiante> findByCursoId(Long cursoId);
    Optional<CursoEstudiante> findByEstudianteIdAndCursoId(Long estudianteId, Long cursoId);
    boolean existsByEstudianteIdAndCursoId(Long estudianteId, Long cursoId);
}

