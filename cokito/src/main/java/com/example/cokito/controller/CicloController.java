package com.example.cokito.controller;

import com.example.cokito.dto.response.CicloResponse;
import com.example.cokito.service.CicloService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para gestionar los ciclos académicos
 * RF01: Mostrar los 8 ciclos disponibles en la plataforma
 */
@RestController
@RequestMapping("/api/ciclos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CicloController {

    private final CicloService cicloService;

    /**
     * RF01: Obtiene los 8 ciclos disponibles en la plataforma
     * Endpoint público para mostrar los ciclos en la pantalla de inicio
     * 
     * @return Lista de ciclos disponibles
     */
    @GetMapping("/disponibles")
    public ResponseEntity<?> obtenerCiclosDisponibles() {
        try {
            List<CicloResponse> ciclos = cicloService.obtenerCiclosDisponibles();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", ciclos);
            response.put("total", ciclos.size());
            response.put("message", "Ciclos disponibles obtenidos exitosamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener los ciclos: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene un ciclo específico por su ID
     * 
     * @param id ID del ciclo
     * @return CicloResponse
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerCicloPorId(@PathVariable Long id) {
        try {
            CicloResponse ciclo = cicloService.obtenerCicloPorId(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", ciclo);
            response.put("message", "Ciclo obtenido exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener el ciclo: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene todos los ciclos (activos e inactivos)
     * Requiere autenticación de administrador
     * 
     * @return Lista de todos los ciclos
     */
    @GetMapping
    public ResponseEntity<?> obtenerTodosLosCiclos() {
        try {
            List<CicloResponse> ciclos = cicloService.obtenerTodosLosCiclos();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", ciclos);
            response.put("total", ciclos.size());
            response.put("message", "Ciclos obtenidos exitosamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener los ciclos: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}

