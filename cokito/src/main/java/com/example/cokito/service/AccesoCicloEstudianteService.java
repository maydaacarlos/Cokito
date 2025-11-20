package com.example.cokito.service;

import com.example.cokito.dto.request.AccesoCicloEstudianteRequest;
import com.example.cokito.dto.response.AccesoCicloEstudianteResponse;
import com.example.cokito.model.entity.AccesoCicloEstudiante;
import com.example.cokito.model.entity.Ciclo;
import com.example.cokito.model.entity.Estudiante;
import com.example.cokito.model.entity.Trabajador;
import com.example.cokito.repository.AccesoCicloEstudianteRepository;
import com.example.cokito.repository.CicloRepository;
import com.example.cokito.repository.EstudianteRepository;
import com.example.cokito.repository.TrabajadorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestionar el acceso de estudiantes a ciclos
 * RF02: Los administradores deben poder habilitar o restringir el acceso a ciclos para cada estudiante
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccesoCicloEstudianteService {

    private final AccesoCicloEstudianteRepository accesoRepository;
    private final EstudianteRepository estudianteRepository;
    private final CicloRepository cicloRepository;
    private final TrabajadorRepository trabajadorRepository;

    /**
     * Crea o actualiza el acceso de un estudiante a un ciclo
     * Si ya existe un registro, lo actualiza; si no, crea uno nuevo
     * 
     * @param request Datos del acceso
     * @param trabajadorId ID del trabajador (administrador) que realiza la acción
     * @return AccesoCicloEstudianteResponse
     */
    @Transactional
    public AccesoCicloEstudianteResponse gestionarAcceso(AccesoCicloEstudianteRequest request, Long trabajadorId) {
        // Validar que el estudiante existe
        Estudiante estudiante = estudianteRepository.findById(request.getEstudianteId())
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado con ID: " + request.getEstudianteId()));

        // Validar que el ciclo existe
        Ciclo ciclo = cicloRepository.findById(request.getCicloId())
                .orElseThrow(() -> new RuntimeException("Ciclo no encontrado con ID: " + request.getCicloId()));

        // Validar que el trabajador existe
        Trabajador trabajador = trabajadorRepository.findById(trabajadorId)
                .orElseThrow(() -> new RuntimeException("Trabajador no encontrado con ID: " + trabajadorId));

        // Buscar si ya existe un registro de acceso
        AccesoCicloEstudiante acceso = accesoRepository
                .findByEstudianteIdAndCicloId(request.getEstudianteId(), request.getCicloId())
                .orElse(null);

        if (acceso == null) {
            // Crear nuevo registro
            acceso = new AccesoCicloEstudiante();
            acceso.setEstudiante(estudiante);
            acceso.setCiclo(ciclo);
            acceso.setAccesoHabilitado(request.getAccesoHabilitado());
            acceso.setHabilitadoPor(trabajador);
            acceso.setFechaHabilitacion(LocalDate.now());
            acceso.setMotivo(request.getMotivo());
        } else {
            // Actualizar registro existente
            acceso.setAccesoHabilitado(request.getAccesoHabilitado());
            acceso.setHabilitadoPor(trabajador);
            acceso.setFechaHabilitacion(LocalDate.now());
            if (request.getMotivo() != null && !request.getMotivo().isEmpty()) {
                acceso.setMotivo(request.getMotivo());
            }
        }

        acceso = accesoRepository.save(acceso);
        return mapToResponse(acceso);
    }

    /**
     * Obtiene todos los accesos de un estudiante
     * 
     * @param estudianteId ID del estudiante
     * @return Lista de accesos del estudiante
     */
    public List<AccesoCicloEstudianteResponse> obtenerAccesosPorEstudiante(Long estudianteId) {
        // Validar que el estudiante existe
        estudianteRepository.findById(estudianteId)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado con ID: " + estudianteId));

        List<AccesoCicloEstudiante> accesos = accesoRepository.findByEstudianteId(estudianteId);
        return accesos.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene todos los accesos habilitados de un estudiante
     * 
     * @param estudianteId ID del estudiante
     * @return Lista de accesos habilitados del estudiante
     */
    public List<AccesoCicloEstudianteResponse> obtenerAccesosHabilitadosPorEstudiante(Long estudianteId) {
        // Validar que el estudiante existe
        estudianteRepository.findById(estudianteId)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado con ID: " + estudianteId));

        List<AccesoCicloEstudiante> accesos = accesoRepository.findByEstudianteIdAndAccesoHabilitado(estudianteId, true);
        return accesos.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene todos los accesos (para administradores)
     * 
     * @return Lista de todos los accesos
     */
    public List<AccesoCicloEstudianteResponse> obtenerTodosLosAccesos() {
        List<AccesoCicloEstudiante> accesos = accesoRepository.findAll();
        return accesos.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene un acceso específico por ID
     * 
     * @param id ID del acceso
     * @return AccesoCicloEstudianteResponse
     */
    public AccesoCicloEstudianteResponse obtenerAccesoPorId(Long id) {
        AccesoCicloEstudiante acceso = accesoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Acceso no encontrado con ID: " + id));
        return mapToResponse(acceso);
    }

    /**
     * Verifica si un estudiante tiene acceso habilitado a un ciclo
     * 
     * @param estudianteId ID del estudiante
     * @param cicloId ID del ciclo
     * @return true si tiene acceso habilitado, false en caso contrario
     */
    public Boolean verificarAcceso(Long estudianteId, Long cicloId) {
        return accesoRepository.findByEstudianteIdAndCicloId(estudianteId, cicloId)
                .map(AccesoCicloEstudiante::getAccesoHabilitado)
                .orElse(false); // Si no existe registro, no tiene acceso
    }

    /**
     * Elimina un acceso (restricción permanente)
     * 
     * @param id ID del acceso a eliminar
     */
    @Transactional
    public void eliminarAcceso(Long id) {
        AccesoCicloEstudiante acceso = accesoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Acceso no encontrado con ID: " + id));
        accesoRepository.delete(acceso);
    }

    /**
     * Mapea una entidad AccesoCicloEstudiante a AccesoCicloEstudianteResponse
     */
    private AccesoCicloEstudianteResponse mapToResponse(AccesoCicloEstudiante acceso) {
        // Cargar las relaciones lazy si es necesario
        Estudiante estudiante = acceso.getEstudiante();
        Ciclo ciclo = acceso.getCiclo();
        Trabajador trabajador = acceso.getHabilitadoPor();

        return AccesoCicloEstudianteResponse.builder()
                .id(acceso.getId())
                .estudianteId(estudiante != null ? estudiante.getId() : null)
                .estudianteNombre(estudiante != null ? estudiante.getNombre() : null)
                .estudianteApellido(estudiante != null ? estudiante.getApellido() : null)
                .cicloId(ciclo != null ? ciclo.getId() : null)
                .cicloNombre(ciclo != null ? ciclo.getNombreArea() : null)
                .accesoHabilitado(acceso.getAccesoHabilitado())
                .habilitadoPorId(trabajador != null ? trabajador.getId() : null)
                .habilitadoPorNombre(trabajador != null ? trabajador.getNombre() : null)
                .fechaHabilitacion(acceso.getFechaHabilitacion())
                .motivo(acceso.getMotivo())
                .createdAt(acceso.getCreatedAt() != null ? acceso.getCreatedAt().toLocalDate() : null)
                .updatedAt(acceso.getUpdatedAt() != null ? acceso.getUpdatedAt().toLocalDate() : null)
                .build();
    }
}

