package com.example.cokito.service;

import com.example.cokito.dto.request.AreaAcademicaRequest;
import com.example.cokito.dto.response.AreaAcademicaResponse;
import com.example.cokito.model.entity.AreaAcademica;
import com.example.cokito.model.entity.Ciclo;
import com.example.cokito.repository.AreaAcademicaRepository;
import com.example.cokito.repository.CicloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AreaAcademicaService {

    private final AreaAcademicaRepository areaAcademicaRepository;
    private final CicloRepository cicloRepository;

    /**
     * Obtiene todas las áreas académicas
     * @return Lista de áreas académicas
     */
    public List<AreaAcademicaResponse> obtenerTodasLasAreas() {
        List<AreaAcademica> areas = areaAcademicaRepository.findAll();
        return areas.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene todas las áreas académicas de un ciclo específico, ordenadas por orden
     * @param cicloId ID del ciclo
     * @return Lista de áreas académicas del ciclo
     */
    public List<AreaAcademicaResponse> obtenerAreasPorCiclo(Long cicloId) {
        List<AreaAcademica> areas = areaAcademicaRepository.findByCicloIdOrderByOrdenAsc(cicloId);
        return areas.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene un área académica por su ID
     * @param id ID del área académica
     * @return AreaAcademicaResponse
     */
    public AreaAcademicaResponse obtenerAreaPorId(Long id) {
        AreaAcademica area = areaAcademicaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Área académica no encontrada con ID: " + id));
        return mapToResponse(area);
    }

    /**
     * Crea una nueva área académica
     * @param request Datos del área académica
     * @return AreaAcademicaResponse creada
     */
    @Transactional
    public AreaAcademicaResponse crearAreaAcademica(AreaAcademicaRequest request) {
        Ciclo ciclo = cicloRepository.findById(request.getCicloId())
                .orElseThrow(() -> new RuntimeException("Ciclo no encontrado con ID: " + request.getCicloId()));

        AreaAcademica area = new AreaAcademica();
        area.setNombre(request.getNombre());
        area.setDescripcion(request.getDescripcion());
        area.setCiclo(ciclo);
        area.setOrden(request.getOrden() != null ? request.getOrden() : 1);

        AreaAcademica areaGuardada = areaAcademicaRepository.save(area);
        return mapToResponse(areaGuardada);
    }

    /**
     * Actualiza un área académica existente
     * @param id ID del área académica
     * @param request Datos actualizados
     * @return AreaAcademicaResponse actualizada
     */
    @Transactional
    public AreaAcademicaResponse actualizarAreaAcademica(Long id, AreaAcademicaRequest request) {
        AreaAcademica area = areaAcademicaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Área académica no encontrada con ID: " + id));

        if (request.getCicloId() != null && !request.getCicloId().equals(area.getCiclo().getId())) {
            Ciclo nuevoCiclo = cicloRepository.findById(request.getCicloId())
                    .orElseThrow(() -> new RuntimeException("Ciclo no encontrado con ID: " + request.getCicloId()));
            area.setCiclo(nuevoCiclo);
        }

        if (request.getNombre() != null) {
            area.setNombre(request.getNombre());
        }
        if (request.getDescripcion() != null) {
            area.setDescripcion(request.getDescripcion());
        }
        if (request.getOrden() != null) {
            area.setOrden(request.getOrden());
        }

        AreaAcademica areaActualizada = areaAcademicaRepository.save(area);
        return mapToResponse(areaActualizada);
    }

    /**
     * Elimina un área académica
     * @param id ID del área académica
     */
    @Transactional
    public void eliminarAreaAcademica(Long id) {
        if (!areaAcademicaRepository.existsById(id)) {
            throw new RuntimeException("Área académica no encontrada con ID: " + id);
        }
        areaAcademicaRepository.deleteById(id);
    }

    /**
     * Mapea una entidad AreaAcademica a AreaAcademicaResponse
     */
    private AreaAcademicaResponse mapToResponse(AreaAcademica area) {
        return AreaAcademicaResponse.builder()
                .id(area.getId())
                .nombre(area.getNombre())
                .descripcion(area.getDescripcion())
                .orden(area.getOrden())
                .cicloId(area.getCiclo() != null ? area.getCiclo().getId() : null)
                .cicloNombre(area.getCiclo() != null ? area.getCiclo().getNombreArea() : null)
                .createdAt(area.getCreatedAt())
                .updatedAt(area.getUpdatedAt())
                .build();
    }
}

