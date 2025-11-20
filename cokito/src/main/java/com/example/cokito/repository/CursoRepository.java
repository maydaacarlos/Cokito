package com.example.cokito.repository;

import com.example.cokito.model.entity.AreaAcademica;
import com.example.cokito.model.entity.Ciclo;
import com.example.cokito.model.entity.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CursoRepository extends JpaRepository<Curso, Long> {
    List<Curso> findByCiclo(Ciclo ciclo);
    List<Curso> findByCicloId(Long cicloId);
    List<Curso> findByCicloIdAndEstado(Long cicloId, String estado);
    Optional<Curso> findByIdAndEstado(Long id, String estado);
    List<Curso> findByEstado(String estado);
    List<Curso> findByAreaAcademica(AreaAcademica areaAcademica);
    List<Curso> findByAreaAcademicaId(Long areaAcademicaId);
    List<Curso> findByCicloIdAndAreaAcademicaIdAndEstado(Long cicloId, Long areaAcademicaId, String estado);
}

