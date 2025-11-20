package com.example.cokito.repository;

import com.example.cokito.model.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {
    List<Video> findByCursoId(Long cursoId);
    List<Video> findByCursoIdAndEstadoOrderByOrdenAsc(Long cursoId, String estado);
}

