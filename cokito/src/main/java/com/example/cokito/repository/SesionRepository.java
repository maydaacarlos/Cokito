package com.example.cokito.repository;

import com.example.cokito.model.entity.Sesion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SesionRepository extends JpaRepository<Sesion, Long> {
    List<Sesion> findByCursoId(Long cursoId);
    List<Sesion> findByCursoIdOrderByOrdenAsc(Long cursoId);
}

