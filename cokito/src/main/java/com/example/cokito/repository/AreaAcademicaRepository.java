package com.example.cokito.repository;

import com.example.cokito.model.entity.AreaAcademica;
import com.example.cokito.model.entity.Ciclo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AreaAcademicaRepository extends JpaRepository<AreaAcademica, Long> {
    List<AreaAcademica> findByCiclo(Ciclo ciclo);
    List<AreaAcademica> findByCicloId(Long cicloId);
    List<AreaAcademica> findByCicloIdOrderByOrdenAsc(Long cicloId);
}

