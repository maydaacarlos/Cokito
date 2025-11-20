package com.example.cokito.repository;

import com.example.cokito.model.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {
    List<Material> findByCursoId(Long cursoId);
    List<Material> findByCursoIdOrderByOrdenAsc(Long cursoId);
}

