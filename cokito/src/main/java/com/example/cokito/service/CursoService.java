package com.example.cokito.service;

import com.example.cokito.dto.response.CursoResponse;
import com.example.cokito.dto.response.CursosAgrupadosPorAreaResponse;
import com.example.cokito.model.entity.AreaAcademica;
import com.example.cokito.model.entity.Curso;
import com.example.cokito.repository.AreaAcademicaRepository;
import com.example.cokito.repository.CursoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CursoService {

    private final CursoRepository cursoRepository;
    private final AreaAcademicaRepository areaAcademicaRepository;

    /**
     * Obtiene todos los cursos de un ciclo específico
     * @param cicloId ID del ciclo
     * @return Lista de cursos del ciclo
     */
    public List<CursoResponse> obtenerCursosPorCiclo(Long cicloId) {
        List<Curso> cursos = cursoRepository.findByCicloIdAndEstado(cicloId, "activo");
        return cursos.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene un curso por su ID
     * @param id ID del curso
     * @return CursoResponse
     */
    public CursoResponse obtenerCursoPorId(Long id) {
        Curso curso = cursoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Curso no encontrado con ID: " + id));
        return mapToResponse(curso);
    }

    /**
     * Obtiene todos los cursos activos
     * @return Lista de cursos activos
     */
    public List<CursoResponse> obtenerTodosLosCursos() {
        List<Curso> cursos = cursoRepository.findByEstado("activo");
        return cursos.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene cursos agrupados por área académica dentro de un ciclo (RF03)
     * Cada ciclo debe contener cursos agrupados por áreas temáticas
     * 
     * @param cicloId ID del ciclo
     * @return Lista de áreas académicas con sus cursos agrupados
     */
    public List<CursosAgrupadosPorAreaResponse> obtenerCursosAgrupadosPorArea(Long cicloId) {
        // Obtener todas las áreas académicas del ciclo, ordenadas por orden
        List<AreaAcademica> areas = areaAcademicaRepository.findByCicloIdOrderByOrdenAsc(cicloId);
        
        List<CursosAgrupadosPorAreaResponse> resultado = new ArrayList<>();
        
        // Para cada área académica, obtener sus cursos activos
        for (AreaAcademica area : areas) {
            List<Curso> cursos = cursoRepository.findByCicloIdAndAreaAcademicaIdAndEstado(
                    cicloId, area.getId(), "activo");
            
            List<CursoResponse> cursosResponse = cursos.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            
            CursosAgrupadosPorAreaResponse grupo = CursosAgrupadosPorAreaResponse.builder()
                    .areaId(area.getId())
                    .areaNombre(area.getNombre())
                    .areaDescripcion(area.getDescripcion())
                    .areaOrden(area.getOrden())
                    .cursos(cursosResponse)
                    .totalCursos(cursosResponse.size())
                    .build();
            
            resultado.add(grupo);
        }
        
        // También incluir cursos sin área académica asignada (si los hay)
        List<Curso> cursosSinArea = cursoRepository.findByCicloIdAndEstado(cicloId, "activo")
                .stream()
                .filter(curso -> curso.getAreaAcademica() == null)
                .collect(Collectors.toList());
        
        if (!cursosSinArea.isEmpty()) {
            List<CursoResponse> cursosSinAreaResponse = cursosSinArea.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            
            CursosAgrupadosPorAreaResponse grupoSinArea = CursosAgrupadosPorAreaResponse.builder()
                    .areaId(null)
                    .areaNombre("Sin área asignada")
                    .areaDescripcion("Cursos que no tienen un área académica asignada")
                    .areaOrden(999) // Orden alto para que aparezcan al final
                    .cursos(cursosSinAreaResponse)
                    .totalCursos(cursosSinAreaResponse.size())
                    .build();
            
            resultado.add(grupoSinArea);
        }
        
        return resultado;
    }

    /**
     * Obtiene cursos de un área académica específica
     * 
     * @param areaAcademicaId ID del área académica
     * @return Lista de cursos del área académica
     */
    public List<CursoResponse> obtenerCursosPorAreaAcademica(Long areaAcademicaId) {
        List<Curso> cursos = cursoRepository.findByAreaAcademicaId(areaAcademicaId);
        return cursos.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Mapea una entidad Curso a CursoResponse
     */
    private CursoResponse mapToResponse(Curso curso) {
        return CursoResponse.builder()
                .id(curso.getId())
                .nombre(curso.getNombre())
                .descripcion(curso.getDescripcion())
                .nivel(curso.getNivel())
                .costo(curso.getCosto())
                .duracion(curso.getDuracion())
                .modalidad(curso.getModalidad())
                .fechaInicio(curso.getFechaInicio())
                .fechaFin(curso.getFechaFin())
                .estado(curso.getEstado())
                .cicloId(curso.getCiclo() != null ? curso.getCiclo().getId() : null)
                .cicloNombre(curso.getCiclo() != null ? curso.getCiclo().getNombreArea() : null)
                .docenteId(curso.getDocente() != null ? curso.getDocente().getId() : null)
                .docenteNombre(curso.getDocente() != null ? curso.getDocente().getNombre() : null)
                .areaAcademicaId(curso.getAreaAcademica() != null ? curso.getAreaAcademica().getId() : null)
                .areaAcademicaNombre(curso.getAreaAcademica() != null ? curso.getAreaAcademica().getNombre() : null)
                .build();
    }
}

