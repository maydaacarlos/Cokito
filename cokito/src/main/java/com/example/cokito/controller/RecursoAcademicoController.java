package com.example.cokito.controller;

import com.example.cokito.dto.response.*;
import com.example.cokito.service.RecursoAcademicoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para gestionar los recursos académicos de los cursos (RF04)
 * RF04: Acceso a contenidos académicos por ciclo.
 * Cada ciclo debe contener cursos con recursos que se muestran solo si el usuario está matriculado.
 */
@RestController
@RequestMapping("/api/recursos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RecursoAcademicoController {

    private final RecursoAcademicoService recursoAcademicoService;

    /**
     * Obtiene todos los recursos de un curso (materiales, videos, evaluaciones, sesiones, recursos adicionales)
     * Solo se muestran si el usuario está matriculado (RF04)
     * 
     * @param cursoId ID del curso
     * @return RecursosCursoResponse con todos los recursos del curso
     */
    @GetMapping("/curso/{cursoId}")
    public ResponseEntity<?> obtenerRecursosPorCurso(@PathVariable Long cursoId) {
        try {
            RecursosCursoResponse recursos = recursoAcademicoService.obtenerRecursosPorCurso(cursoId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", recursos);
            response.put("message", "Recursos del curso obtenidos exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener los recursos: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene los materiales de un curso
     * Solo se muestran si el usuario está matriculado (RF04)
     * 
     * @param cursoId ID del curso
     * @return Lista de materiales del curso
     */
    @GetMapping("/curso/{cursoId}/materiales")
    public ResponseEntity<?> obtenerMaterialesPorCurso(@PathVariable Long cursoId) {
        try {
            List<MaterialResponse> materiales = recursoAcademicoService.obtenerMaterialesPorCurso(cursoId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", materiales);
            response.put("total", materiales.size());
            response.put("message", "Materiales del curso obtenidos exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener los materiales: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene los videos de un curso
     * Solo se muestran si el usuario está matriculado (RF04)
     * 
     * @param cursoId ID del curso
     * @return Lista de videos del curso
     */
    @GetMapping("/curso/{cursoId}/videos")
    public ResponseEntity<?> obtenerVideosPorCurso(@PathVariable Long cursoId) {
        try {
            List<VideoResponse> videos = recursoAcademicoService.obtenerVideosPorCurso(cursoId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", videos);
            response.put("total", videos.size());
            response.put("message", "Videos del curso obtenidos exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener los videos: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene las evaluaciones de un curso
     * Solo se muestran si el usuario está matriculado (RF04)
     * 
     * @param cursoId ID del curso
     * @return Lista de evaluaciones del curso
     */
    @GetMapping("/curso/{cursoId}/evaluaciones")
    public ResponseEntity<?> obtenerEvaluacionesPorCurso(@PathVariable Long cursoId) {
        try {
            List<EvaluacionResponse> evaluaciones = recursoAcademicoService.obtenerEvaluacionesPorCurso(cursoId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", evaluaciones);
            response.put("total", evaluaciones.size());
            response.put("message", "Evaluaciones del curso obtenidas exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener las evaluaciones: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene las sesiones de un curso
     * Solo se muestran si el usuario está matriculado (RF04)
     * 
     * @param cursoId ID del curso
     * @return Lista de sesiones del curso
     */
    @GetMapping("/curso/{cursoId}/sesiones")
    public ResponseEntity<?> obtenerSesionesPorCurso(@PathVariable Long cursoId) {
        try {
            List<SesionResponse> sesiones = recursoAcademicoService.obtenerSesionesPorCurso(cursoId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", sesiones);
            response.put("total", sesiones.size());
            response.put("message", "Sesiones del curso obtenidas exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener las sesiones: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene los recursos adicionales de un curso
     * Solo se muestran si el usuario está matriculado (RF04)
     * 
     * @param cursoId ID del curso
     * @return Lista de recursos adicionales del curso
     */
    @GetMapping("/curso/{cursoId}/recursos-adicionales")
    public ResponseEntity<?> obtenerRecursosAdicionalesPorCurso(@PathVariable Long cursoId) {
        try {
            List<RecursoResponse> recursos = recursoAcademicoService.obtenerRecursosAdicionalesPorCurso(cursoId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", recursos);
            response.put("total", recursos.size());
            response.put("message", "Recursos adicionales del curso obtenidos exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener los recursos adicionales: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}

