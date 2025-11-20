package com.example.cokito.controller;

import com.example.cokito.dto.request.AgregarEstudianteCursoRequest;
import com.example.cokito.dto.response.CursoResponse;
import com.example.cokito.dto.response.CursosAgrupadosPorAreaResponse;
import com.example.cokito.service.CursoEstudianteService;
import com.example.cokito.service.CursoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para gestionar los cursos académicos
 */
@RestController
@RequestMapping("/api/cursos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CursoController {

    private final CursoService cursoService;
    private final CursoEstudianteService cursoEstudianteService;

    /**
     * Obtiene cursos agrupados por área académica dentro de un ciclo (RF03)
     * Cada ciclo debe contener cursos agrupados por áreas temáticas
     * Ruta más específica debe ir primero para evitar conflictos de mapeo
     * 
     * @param cicloId ID del ciclo
     * @return Lista de áreas académicas con sus cursos agrupados
     */
    @GetMapping("/ciclo/{cicloId}/agrupados-por-area")
    public ResponseEntity<?> obtenerCursosAgrupadosPorArea(@PathVariable Long cicloId) {
        try {
            List<CursosAgrupadosPorAreaResponse> cursosAgrupados = cursoService.obtenerCursosAgrupadosPorArea(cicloId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", cursosAgrupados);
            response.put("total", cursosAgrupados.size());
            response.put("message", "Cursos agrupados por área académica obtenidos exitosamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener los cursos agrupados: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene todos los cursos de un ciclo específico
     * 
     * @param cicloId ID del ciclo
     * @return Lista de cursos del ciclo
     */
    @GetMapping("/ciclo/{cicloId}")
    public ResponseEntity<?> obtenerCursosPorCiclo(@PathVariable Long cicloId) {
        try {
            List<CursoResponse> cursos = cursoService.obtenerCursosPorCiclo(cicloId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", cursos);
            response.put("total", cursos.size());
            response.put("message", "Cursos obtenidos exitosamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener los cursos: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene todos los cursos de un área académica específica
     * 
     * @param areaAcademicaId ID del área académica
     * @return Lista de cursos del área académica
     */
    @GetMapping("/area/{areaAcademicaId}")
    public ResponseEntity<?> obtenerCursosPorAreaAcademica(@PathVariable Long areaAcademicaId) {
        try {
            List<CursoResponse> cursos = cursoService.obtenerCursosPorAreaAcademica(areaAcademicaId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", cursos);
            response.put("total", cursos.size());
            response.put("message", "Cursos del área académica obtenidos exitosamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener los cursos: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene un curso específico por su ID
     * 
     * @param id ID del curso
     * @return CursoResponse
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerCursoPorId(@PathVariable Long id) {
        try {
            CursoResponse curso = cursoService.obtenerCursoPorId(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", curso);
            response.put("message", "Curso obtenido exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener el curso: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene todos los cursos activos
     * 
     * @return Lista de cursos activos
     */
    @GetMapping
    public ResponseEntity<?> obtenerTodosLosCursos() {
        try {
            List<CursoResponse> cursos = cursoService.obtenerTodosLosCursos();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", cursos);
            response.put("total", cursos.size());
            response.put("message", "Cursos obtenidos exitosamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener los cursos: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Agregar un estudiante a un curso (solo docentes)
     * Los docentes son los únicos que pueden agregar estudiantes a cursos
     * 
     * @param request Datos para agregar estudiante al curso
     * @return Respuesta con el resultado de la operación
     */
    @PostMapping("/agregar-estudiante")
    @PreAuthorize("hasRole('DOCENTE')")
    public ResponseEntity<?> agregarEstudianteACurso(@Valid @RequestBody AgregarEstudianteCursoRequest request) {
        try {
            cursoEstudianteService.agregarEstudianteACurso(request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Estudiante agregado al curso exitosamente");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al agregar el estudiante al curso: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}

