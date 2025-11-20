package com.example.cokito.repository;

import com.example.cokito.model.entity.Trabajador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TrabajadorRepository extends JpaRepository<Trabajador, Long> {
    Optional<Trabajador> findByUsuarioId(Long usuarioId);
    Optional<Trabajador> findByCorreo(String correo);
    
    @Modifying
    @Query("DELETE FROM Trabajador t WHERE t.id = :id")
    void deleteByIdDirect(@Param("id") Long id);
}

