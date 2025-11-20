package com.example.cokito.service;

import com.example.cokito.dto.response.*;
import com.example.cokito.model.entity.*;
import com.example.cokito.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecursoAcademicoService {

    private final CursoRepository cursoRepository;
    private final MaterialRepository materialRepository;
    private final VideoRepository videoRepository;
    private final EvaluacionRepository evaluacionRepository;
    private final SesionRepository sesionRepository;
    private final RecursoRepository recursoRepository;
    private final MatriculaRepository matriculaRepository;
    private final CursoEstudianteRepository cursoEstudianteRepository;
    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;

    /**
     * Verifica si un estudiante está matriculado en un curso
     * Un estudiante está matriculado si:
     * 1. Tiene una matrícula activa en el ciclo del curso, O
     * 2. Está registrado en curso_estudiante para ese curso
     */
    public boolean verificarMatricula(Long estudianteId, Long cursoId) {
        // Obtener el curso para verificar su ciclo
        Curso curso = cursoRepository.findById(cursoId)
                .orElseThrow(() -> new RuntimeException("Curso no encontrado con ID: " + cursoId));

        Long cicloId = curso.getCiclo().getId();

        // Verificar si el estudiante está registrado en curso_estudiante
        boolean tieneCursoEstudiante = cursoEstudianteRepository.existsByEstudianteIdAndCursoId(estudianteId, cursoId);

        // Verificar si el estudiante tiene una matrícula en el ciclo del curso
        List<Matricula> matriculas = matriculaRepository.findByEstudianteId(estudianteId);
        boolean tieneMatriculaEnCiclo = matriculas.stream()
                .anyMatch(matricula -> matricula.getCiclo().getId().equals(cicloId));

        return tieneCursoEstudiante || tieneMatriculaEnCiclo;
    }

    /**
     * Obtiene el estudiante asociado al usuario autenticado
     */
    public Estudiante obtenerEstudianteAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Usuario no autenticado");
        }

        String username = authentication.getName();
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + username));

        return estudianteRepository.findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado para el usuario: " + username));
    }

    /**
     * Obtiene todos los recursos de un curso (RF04)
     * Solo se muestran si el usuario está matriculado
     */
    public RecursosCursoResponse obtenerRecursosPorCurso(Long cursoId) {
        // Obtener el estudiante autenticado
        Estudiante estudiante = obtenerEstudianteAutenticado();

        // Verificar matrícula
        if (!verificarMatricula(estudiante.getId(), cursoId)) {
            throw new RuntimeException("No tiene acceso a los recursos de este curso. Debe estar matriculado.");
        }

        // Obtener el curso
        Curso curso = cursoRepository.findById(cursoId)
                .orElseThrow(() -> new RuntimeException("Curso no encontrado con ID: " + cursoId));

        // Obtener todos los recursos
        List<Material> materiales = materialRepository.findByCursoIdOrderByOrdenAsc(cursoId);
        List<Video> videos = videoRepository.findByCursoIdAndEstadoOrderByOrdenAsc(cursoId, "activo");
        List<Evaluacion> evaluaciones = evaluacionRepository.findByCursoId(cursoId);
        List<Sesion> sesiones = sesionRepository.findByCursoIdOrderByOrdenAsc(cursoId);
        List<Recurso> recursos = recursoRepository.findByCursoId(cursoId);

        // Mapear a DTOs
        List<MaterialResponse> materialesResponse = materiales.stream()
                .map(this::mapToMaterialResponse)
                .collect(Collectors.toList());

        List<VideoResponse> videosResponse = videos.stream()
                .map(this::mapToVideoResponse)
                .collect(Collectors.toList());

        List<EvaluacionResponse> evaluacionesResponse = evaluaciones.stream()
                .map(this::mapToEvaluacionResponse)
                .collect(Collectors.toList());

        List<SesionResponse> sesionesResponse = sesiones.stream()
                .map(this::mapToSesionResponse)
                .collect(Collectors.toList());

        List<RecursoResponse> recursosResponse = recursos.stream()
                .map(this::mapToRecursoResponse)
                .collect(Collectors.toList());

        return RecursosCursoResponse.builder()
                .cursoId(curso.getId())
                .cursoNombre(curso.getNombre())
                .materiales(materialesResponse)
                .videos(videosResponse)
                .evaluaciones(evaluacionesResponse)
                .sesiones(sesionesResponse)
                .recursos(recursosResponse)
                .totalMateriales(materialesResponse.size())
                .totalVideos(videosResponse.size())
                .totalEvaluaciones(evaluacionesResponse.size())
                .totalSesiones(sesionesResponse.size())
                .totalRecursos(recursosResponse.size())
                .build();
    }

    /**
     * Obtiene solo los materiales de un curso (RF04)
     */
    public List<MaterialResponse> obtenerMaterialesPorCurso(Long cursoId) {
        Estudiante estudiante = obtenerEstudianteAutenticado();
        if (!verificarMatricula(estudiante.getId(), cursoId)) {
            throw new RuntimeException("No tiene acceso a los materiales de este curso. Debe estar matriculado.");
        }

        return materialRepository.findByCursoIdOrderByOrdenAsc(cursoId).stream()
                .map(this::mapToMaterialResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene solo los videos de un curso (RF04)
     */
    public List<VideoResponse> obtenerVideosPorCurso(Long cursoId) {
        Estudiante estudiante = obtenerEstudianteAutenticado();
        if (!verificarMatricula(estudiante.getId(), cursoId)) {
            throw new RuntimeException("No tiene acceso a los videos de este curso. Debe estar matriculado.");
        }

        return videoRepository.findByCursoIdAndEstadoOrderByOrdenAsc(cursoId, "activo").stream()
                .map(this::mapToVideoResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene solo las evaluaciones de un curso (RF04)
     */
    public List<EvaluacionResponse> obtenerEvaluacionesPorCurso(Long cursoId) {
        Estudiante estudiante = obtenerEstudianteAutenticado();
        if (!verificarMatricula(estudiante.getId(), cursoId)) {
            throw new RuntimeException("No tiene acceso a las evaluaciones de este curso. Debe estar matriculado.");
        }

        return evaluacionRepository.findByCursoId(cursoId).stream()
                .map(this::mapToEvaluacionResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene solo las sesiones de un curso (RF04)
     */
    public List<SesionResponse> obtenerSesionesPorCurso(Long cursoId) {
        Estudiante estudiante = obtenerEstudianteAutenticado();
        if (!verificarMatricula(estudiante.getId(), cursoId)) {
            throw new RuntimeException("No tiene acceso a las sesiones de este curso. Debe estar matriculado.");
        }

        return sesionRepository.findByCursoIdOrderByOrdenAsc(cursoId).stream()
                .map(this::mapToSesionResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene solo los recursos adicionales de un curso (RF04)
     */
    public List<RecursoResponse> obtenerRecursosAdicionalesPorCurso(Long cursoId) {
        Estudiante estudiante = obtenerEstudianteAutenticado();
        if (!verificarMatricula(estudiante.getId(), cursoId)) {
            throw new RuntimeException("No tiene acceso a los recursos adicionales de este curso. Debe estar matriculado.");
        }

        return recursoRepository.findByCursoId(cursoId).stream()
                .map(this::mapToRecursoResponse)
                .collect(Collectors.toList());
    }

    // Métodos de mapeo
    private MaterialResponse mapToMaterialResponse(Material material) {
        return MaterialResponse.builder()
                .id(material.getId())
                .cursoId(material.getCurso().getId())
                .nombreMaterial(material.getNombreMaterial())
                .tipo(material.getTipo())
                .descripcion(material.getDescripcion())
                .pathMaterial(material.getPathMaterial())
                .orden(material.getOrden())
                .esPublico(material.getEsPublico())
                .subidoPorId(material.getSubidoPor() != null ? material.getSubidoPor().getId() : null)
                .subidoPorNombre(material.getSubidoPor() != null ? material.getSubidoPor().getNombre() : null)
                .build();
    }

    private VideoResponse mapToVideoResponse(Video video) {
        return VideoResponse.builder()
                .id(video.getId())
                .cursoId(video.getCurso().getId())
                .titulo(video.getTitulo())
                .descripcion(video.getDescripcion())
                .urlYoutube(video.getUrlYoutube())
                .videoIdYoutube(video.getVideoIdYoutube())
                .duracion(video.getDuracion())
                .orden(video.getOrden())
                .estado(video.getEstado())
                .build();
    }

    private EvaluacionResponse mapToEvaluacionResponse(Evaluacion evaluacion) {
        return EvaluacionResponse.builder()
                .id(evaluacion.getId())
                .cursoId(evaluacion.getCurso().getId())
                .nombre(evaluacion.getNombre())
                .descripcion(evaluacion.getDescripcion())
                .tipo(evaluacion.getTipo())
                .fechaInicio(evaluacion.getFechaInicio())
                .fechaFin(evaluacion.getFechaFin())
                .puntajeMaximo(evaluacion.getPuntajeMaximo())
                .creadoPorId(evaluacion.getCreadoPor().getId())
                .creadoPorNombre(evaluacion.getCreadoPor().getNombre())
                .build();
    }

    private SesionResponse mapToSesionResponse(Sesion sesion) {
        return SesionResponse.builder()
                .id(sesion.getId())
                .cursoId(sesion.getCurso().getId())
                .nombre(sesion.getNombre())
                .descripcion(sesion.getDescripcion())
                .fechaProgramada(sesion.getFechaProgramada())
                .horaInicio(sesion.getHoraInicio())
                .horaFin(sesion.getHoraFin())
                .orden(sesion.getOrden())
                .estado(sesion.getEstado())
                .contenido(sesion.getContenido())
                .build();
    }

    private RecursoResponse mapToRecursoResponse(Recurso recurso) {
        return RecursoResponse.builder()
                .id(recurso.getId())
                .cursoId(recurso.getCurso().getId())
                .nombre(recurso.getNombre())
                .tipo(recurso.getTipo())
                .url(recurso.getUrl())
                .descripcion(recurso.getDescripcion())
                .subidoPorId(recurso.getSubidoPor() != null ? recurso.getSubidoPor().getId() : null)
                .subidoPorNombre(recurso.getSubidoPor() != null ? recurso.getSubidoPor().getNombre() : null)
                .build();
    }
}

