package com.example.cokito.repository;

import com.example.cokito.model.entity.Academia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AcademiaRepository extends JpaRepository<Academia, Long> {
    Optional<Academia> findById(Long id);
}

