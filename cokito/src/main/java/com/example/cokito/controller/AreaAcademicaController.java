package com.example.cokito.controller;

import com.example.cokito.dto.request.AreaAcademicaRequest;
import com.example.cokito.dto.response.AreaAcademicaResponse;
import com.example.cokito.service.AreaAcademicaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para gestionar las áreas académicas (RF03: Agrupar cursos por áreas académicas)
 */
@RestController
@RequestMapping("/api/areas-academicas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AreaAcademicaController {

    private final AreaAcademicaService areaAcademicaService;

    /**
     * Obtiene todas las áreas académicas de un ciclo específico (RF03)
     * Ruta más específica debe ir primero para evitar conflictos de mapeo
     * 
     * @param cicloId ID del ciclo
     * @return Lista de áreas académicas del ciclo, ordenadas por orden
     */
    @GetMapping("/ciclo/{cicloId}")
    public ResponseEntity<?> obtenerAreasPorCiclo(@PathVariable Long cicloId) {
        try {
            List<AreaAcademicaResponse> areas = areaAcademicaService.obtenerAreasPorCiclo(cicloId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", areas);
            response.put("total", areas.size());
            response.put("message", "Áreas académicas del ciclo obtenidas exitosamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener las áreas académicas: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene un área académica específica por su ID
     * 
     * @param id ID del área académica
     * @return AreaAcademicaResponse
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerAreaPorId(@PathVariable Long id) {
        try {
            AreaAcademicaResponse area = areaAcademicaService.obtenerAreaPorId(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", area);
            response.put("message", "Área académica obtenida exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener el área académica: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Crea una nueva área académica
     * 
     * @param request Datos del área académica
     * @return AreaAcademicaResponse creada
     */
    @PostMapping
    public ResponseEntity<?> crearAreaAcademica(@Valid @RequestBody AreaAcademicaRequest request) {
        try {
            AreaAcademicaResponse area = areaAcademicaService.crearAreaAcademica(request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", area);
            response.put("message", "Área académica creada exitosamente");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al crear el área académica: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Actualiza un área académica existente
     * 
     * @param id ID del área académica
     * @param request Datos actualizados
     * @return AreaAcademicaResponse actualizada
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarAreaAcademica(
            @PathVariable Long id,
            @Valid @RequestBody AreaAcademicaRequest request) {
        try {
            AreaAcademicaResponse area = areaAcademicaService.actualizarAreaAcademica(id, request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", area);
            response.put("message", "Área académica actualizada exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al actualizar el área académica: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Elimina un área académica
     * 
     * @param id ID del área académica
     * @return Respuesta de confirmación
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarAreaAcademica(@PathVariable Long id) {
        try {
            areaAcademicaService.eliminarAreaAcademica(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Área académica eliminada exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al eliminar el área académica: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene todas las áreas académicas
     * Ruta más genérica debe ir al final
     * 
     * @return Lista de áreas académicas
     */
    @GetMapping
    public ResponseEntity<?> obtenerTodasLasAreas() {
        try {
            List<AreaAcademicaResponse> areas = areaAcademicaService.obtenerTodasLasAreas();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", areas);
            response.put("total", areas.size());
            response.put("message", "Áreas académicas obtenidas exitosamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener las áreas académicas: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}

