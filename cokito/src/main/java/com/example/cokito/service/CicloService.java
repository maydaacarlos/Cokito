package com.example.cokito.service;

import com.example.cokito.dto.response.CicloResponse;
import com.example.cokito.model.entity.Ciclo;
import com.example.cokito.repository.CicloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CicloService {

    private final CicloRepository cicloRepository;

    /**
     * Obtiene todos los ciclos activos disponibles (RF01: 8 ciclos)
     * @return Lista de ciclos activos
     */
    public List<CicloResponse> obtenerCiclosDisponibles() {
        List<Ciclo> ciclos = cicloRepository.findByEstadoOrderByIdAsc("activo");
        return ciclos.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene un ciclo por su ID
     * @param id ID del ciclo
     * @return CicloResponse
     */
    public CicloResponse obtenerCicloPorId(Long id) {
        Ciclo ciclo = cicloRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ciclo no encontrado con ID: " + id));
        return mapToResponse(ciclo);
    }

    /**
     * Obtiene todos los ciclos (activos e inactivos)
     * @return Lista de todos los ciclos
     */
    public List<CicloResponse> obtenerTodosLosCiclos() {
        List<Ciclo> ciclos = cicloRepository.findAll();
        return ciclos.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Mapea una entidad Ciclo a CicloResponse
     */
    private CicloResponse mapToResponse(Ciclo ciclo) {
        return CicloResponse.builder()
                .id(ciclo.getId())
                .nombreArea(ciclo.getNombreArea())
                .descripcion(ciclo.getDescripcion())
                .nivelComplejidad(ciclo.getNivelComplejidad())
                .fechaInicio(ciclo.getFechaInicio())
                .fechaFin(ciclo.getFechaFin())
                .estado(ciclo.getEstado())
                .build();
    }
}

