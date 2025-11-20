package com.example.cokito.service;

import com.example.cokito.dto.request.AgregarEstudianteCursoRequest;
import com.example.cokito.model.entity.Ciclo;
import com.example.cokito.model.entity.Curso;
import com.example.cokito.model.entity.CursoEstudiante;
import com.example.cokito.model.entity.Estudiante;
import com.example.cokito.model.entity.Matricula;
import com.example.cokito.model.entity.Trabajador;
import com.example.cokito.model.entity.Usuario;
import com.example.cokito.repository.CursoEstudianteRepository;
import com.example.cokito.repository.CursoRepository;
import com.example.cokito.repository.EstudianteRepository;
import com.example.cokito.repository.MatriculaRepository;
import com.example.cokito.repository.TrabajadorRepository;
import com.example.cokito.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class CursoEstudianteService {

    private final CursoEstudianteRepository cursoEstudianteRepository;
    private final EstudianteRepository estudianteRepository;
    private final CursoRepository cursoRepository;
    private final MatriculaRepository matriculaRepository;
    private final UsuarioRepository usuarioRepository;
    private final TrabajadorRepository trabajadorRepository;

    @Transactional
    public CursoEstudiante agregarEstudianteACurso(AgregarEstudianteCursoRequest request) {
        // Validar que solo los docentes pueden agregar estudiantes a cursos
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Usuario no autenticado");
        }
        
        String username = authentication.getName();
        Usuario usuarioActual = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        if (usuarioActual.getRol() != Usuario.Rol.docente) {
            throw new RuntimeException("Solo los docentes pueden agregar estudiantes a cursos");
        }
        
        // Validar que el estudiante existe
        Estudiante estudiante = estudianteRepository.findById(request.getEstudianteId())
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));

        // Validar que el curso existe
        Curso curso = cursoRepository.findById(request.getCursoId())
                .orElseThrow(() -> new RuntimeException("Curso no encontrado"));

        // Obtener el ciclo del curso
        Ciclo ciclo = curso.getCiclo();
        if (ciclo == null) {
            throw new RuntimeException("El curso no tiene un ciclo asociado");
        }

        // Obtener o crear la matrícula
        Matricula matricula;
        if (request.getMatriculaId() != null) {
            // Si se proporciona un matriculaId, validarlo
            matricula = matriculaRepository.findById(request.getMatriculaId())
                    .orElseThrow(() -> new RuntimeException("Matrícula no encontrada"));

            // Validar que la matrícula pertenece al estudiante
            if (!matricula.getEstudiante().getId().equals(estudiante.getId())) {
                throw new RuntimeException("La matrícula no pertenece al estudiante especificado");
            }

            // Validar que la matrícula es del mismo ciclo que el curso
            if (!matricula.getCiclo().getId().equals(ciclo.getId())) {
                throw new RuntimeException("La matrícula no corresponde al ciclo del curso");
            }
        } else {
            // Buscar una matrícula existente del estudiante en el ciclo del curso
            matricula = matriculaRepository.findByEstudianteIdAndCicloId(
                    estudiante.getId(), ciclo.getId())
                    .orElse(null);

            // Si no existe, crear una nueva matrícula automáticamente
            if (matricula == null) {
                // Obtener el trabajador (docente) autenticado
                Trabajador trabajador = trabajadorRepository.findByUsuarioId(usuarioActual.getId())
                        .orElseThrow(() -> new RuntimeException("Trabajador no encontrado para el docente autenticado"));

                // Crear nueva matrícula con valores por defecto
                matricula = new Matricula();
                matricula.setFecha(LocalDate.now());
                matricula.setMonto(BigDecimal.ZERO);
                matricula.setMetodoPago("Por definir");
                matricula.setEstadoPago("pendiente");
                matricula.setNombrePago(estudiante.getNombre() + " " + (estudiante.getApellido() != null ? estudiante.getApellido() : ""));
                matricula.setTrabajador(trabajador);
                matricula.setCiclo(ciclo);
                matricula.setEstudiante(estudiante);
                matricula = matriculaRepository.save(matricula);
            }
        }

        // Validar que no esté ya inscrito en el curso
        if (cursoEstudianteRepository.existsByEstudianteIdAndCursoId(
                request.getEstudianteId(), request.getCursoId())) {
            throw new RuntimeException("El estudiante ya está inscrito en este curso");
        }

        // Crear la relación curso-estudiante
        CursoEstudiante cursoEstudiante = new CursoEstudiante();
        cursoEstudiante.setEstudiante(estudiante);
        cursoEstudiante.setCurso(curso);
        cursoEstudiante.setMatricula(matricula);
        cursoEstudiante.setProgreso(request.getProgreso() != null ? request.getProgreso() : BigDecimal.ZERO);
        cursoEstudiante.setCalificacionFinal(request.getCalificacionFinal());
        cursoEstudiante.setEstado(request.getEstado() != null ? request.getEstado() : "activo");

        return cursoEstudianteRepository.save(cursoEstudiante);
    }

    @Transactional(readOnly = true)
    public boolean estudianteEstaInscritoEnCurso(Long estudianteId, Long cursoId) {
        return cursoEstudianteRepository.existsByEstudianteIdAndCursoId(estudianteId, cursoId);
    }
}

