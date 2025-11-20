package com.example.cokito.repository;

import com.example.cokito.model.entity.Ciclo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CicloRepository extends JpaRepository<Ciclo, Long> {
    List<Ciclo> findByEstado(String estado);
    List<Ciclo> findByEstadoOrderByIdAsc(String estado);
    Optional<Ciclo> findByIdAndEstado(Long id, String estado);
}

