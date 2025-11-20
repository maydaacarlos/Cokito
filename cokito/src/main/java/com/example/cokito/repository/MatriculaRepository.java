package com.example.cokito.repository;

import com.example.cokito.model.entity.Estudiante;
import com.example.cokito.model.entity.Matricula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatriculaRepository extends JpaRepository<Matricula, Long> {
    List<Matricula> findByEstudiante(Estudiante estudiante);
    List<Matricula> findByEstudianteId(Long estudianteId);
    List<Matricula> findByCicloId(Long cicloId);
    Optional<Matricula> findByEstudianteIdAndCicloId(Long estudianteId, Long cicloId);
}

