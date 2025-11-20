package com.example.cokito.repository;

import com.example.cokito.model.entity.AccesoCicloEstudiante;
import com.example.cokito.model.entity.Ciclo;
import com.example.cokito.model.entity.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccesoCicloEstudianteRepository extends JpaRepository<AccesoCicloEstudiante, Long> {
    Optional<AccesoCicloEstudiante> findByEstudianteAndCiclo(Estudiante estudiante, Ciclo ciclo);
    Optional<AccesoCicloEstudiante> findByEstudianteIdAndCicloId(Long estudianteId, Long cicloId);
    List<AccesoCicloEstudiante> findByEstudianteId(Long estudianteId);
    List<AccesoCicloEstudiante> findByEstudianteIdAndAccesoHabilitado(Long estudianteId, Boolean accesoHabilitado);
}

