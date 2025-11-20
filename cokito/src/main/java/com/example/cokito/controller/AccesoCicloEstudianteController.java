package com.example.cokito.controller;

import com.example.cokito.dto.request.AccesoCicloEstudianteRequest;
import com.example.cokito.dto.response.AccesoCicloEstudianteResponse;
import com.example.cokito.model.entity.Trabajador;
import com.example.cokito.model.entity.Usuario;
import com.example.cokito.repository.TrabajadorRepository;
import com.example.cokito.repository.UsuarioRepository;
import com.example.cokito.service.AccesoCicloEstudianteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para gestionar el acceso de estudiantes a ciclos
 * RF02: Gestión de acceso diferenciado según rol
 * Los administradores deben poder habilitar o restringir el acceso a ciclos para cada estudiante
 */
@RestController
@RequestMapping("/api/accesos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AccesoCicloEstudianteController {

    private final AccesoCicloEstudianteService accesoService;
    private final UsuarioRepository usuarioRepository;
    private final TrabajadorRepository trabajadorRepository;

    /**
     * Obtiene el trabajador (administrador) desde el usuario autenticado
     */
    private Trabajador obtenerTrabajadorAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + username));
        
        return trabajadorRepository.findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new RuntimeException("Trabajador no encontrado para el usuario: " + username));
    }

    /**
     * RF02: Habilitar o restringir el acceso de un estudiante a un ciclo
     * Solo administradores pueden realizar esta acción
     * 
     * POST /api/accesos
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> gestionarAcceso(@Valid @RequestBody AccesoCicloEstudianteRequest request) {
        try {
            Trabajador trabajador = obtenerTrabajadorAutenticado();
            AccesoCicloEstudianteResponse response = accesoService.gestionarAcceso(request, trabajador.getId());
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", response);
            result.put("message", request.getAccesoHabilitado() 
                    ? "Acceso habilitado exitosamente" 
                    : "Acceso restringido exitosamente");
            
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al gestionar el acceso: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene todos los accesos de un estudiante específico
     * Solo administradores pueden ver todos los accesos
     * 
     * GET /api/accesos/estudiante/{estudianteId}
     */
    @GetMapping("/estudiante/{estudianteId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> obtenerAccesosPorEstudiante(@PathVariable Long estudianteId) {
        try {
            List<AccesoCicloEstudianteResponse> accesos = accesoService.obtenerAccesosPorEstudiante(estudianteId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", accesos);
            result.put("total", accesos.size());
            result.put("message", "Accesos del estudiante obtenidos exitosamente");
            
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener los accesos: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene solo los accesos habilitados de un estudiante
     * Los estudiantes pueden ver sus propios accesos habilitados
     * 
     * GET /api/accesos/estudiante/{estudianteId}/habilitados
     */
    @GetMapping("/estudiante/{estudianteId}/habilitados")
    @PreAuthorize("hasAnyRole('ADMIN', 'ESTUDIANTE')")
    public ResponseEntity<?> obtenerAccesosHabilitadosPorEstudiante(@PathVariable Long estudianteId) {
        try {
            List<AccesoCicloEstudianteResponse> accesos = accesoService.obtenerAccesosHabilitadosPorEstudiante(estudianteId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", accesos);
            result.put("total", accesos.size());
            result.put("message", "Accesos habilitados obtenidos exitosamente");
            
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener los accesos: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Verifica si un estudiante tiene acceso habilitado a un ciclo
     * 
     * GET /api/accesos/verificar?estudianteId={estudianteId}&cicloId={cicloId}
     */
    @GetMapping("/verificar")
    @PreAuthorize("hasAnyRole('ADMIN', 'ESTUDIANTE')")
    public ResponseEntity<?> verificarAcceso(
            @RequestParam Long estudianteId,
            @RequestParam Long cicloId) {
        try {
            Boolean tieneAcceso = accesoService.verificarAcceso(estudianteId, cicloId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("tieneAcceso", tieneAcceso);
            result.put("estudianteId", estudianteId);
            result.put("cicloId", cicloId);
            result.put("message", tieneAcceso 
                    ? "El estudiante tiene acceso habilitado al ciclo" 
                    : "El estudiante no tiene acceso habilitado al ciclo");
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al verificar el acceso: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene un acceso específico por ID
     * Solo administradores pueden ver detalles de accesos
     * 
     * GET /api/accesos/{id}
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> obtenerAccesoPorId(@PathVariable Long id) {
        try {
            AccesoCicloEstudianteResponse acceso = accesoService.obtenerAccesoPorId(id);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", acceso);
            result.put("message", "Acceso obtenido exitosamente");
            
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener el acceso: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Obtiene todos los accesos del sistema
     * Solo administradores pueden ver todos los accesos
     * 
     * GET /api/accesos
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> obtenerTodosLosAccesos() {
        try {
            List<AccesoCicloEstudianteResponse> accesos = accesoService.obtenerTodosLosAccesos();
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", accesos);
            result.put("total", accesos.size());
            result.put("message", "Accesos obtenidos exitosamente");
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al obtener los accesos: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Elimina un acceso (restricción permanente)
     * Solo administradores pueden eliminar accesos
     * 
     * DELETE /api/accesos/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> eliminarAcceso(@PathVariable Long id) {
        try {
            accesoService.eliminarAcceso(id);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Acceso eliminado exitosamente");
            
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al eliminar el acceso: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}

