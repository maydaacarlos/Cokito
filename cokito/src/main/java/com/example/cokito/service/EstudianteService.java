package com.example.cokito.service;

import com.example.cokito.dto.request.EstudianteRequest;
import com.example.cokito.dto.response.EstudianteResponse;
import com.example.cokito.model.entity.Academia;
import com.example.cokito.model.entity.Estudiante;
import com.example.cokito.model.entity.Usuario;
import com.example.cokito.repository.AcademiaRepository;
import com.example.cokito.repository.EstudianteRepository;
import com.example.cokito.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;
    private final AcademiaRepository academiaRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public EstudianteResponse crearEstudiante(EstudianteRequest request) {
        // Validar que solo admin@cokito.com puede crear estudiantes
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Usuario no autenticado");
        }
        
        String username = authentication.getName();
        Usuario usuarioActual = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        if (!"admin@cokito.com".equals(usuarioActual.getEmail())) {
            throw new RuntimeException("Solo el administrador principal (admin@cokito.com) puede crear estudiantes");
        }
        
        // Validar que el email y username no existan
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }
        if (usuarioRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("El nombre de usuario ya existe");
        }
        
        // Validar DNI si se proporciona
        if (request.getDni() != null && !request.getDni().isEmpty()) {
            if (estudianteRepository.findByDni(request.getDni()).isPresent()) {
                throw new RuntimeException("El DNI ya está registrado");
            }
        }

        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setUsername(request.getUsername());
        usuario.setEmail(request.getEmail());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setRol(Usuario.Rol.estudiante);
        usuario.setEnabled(true);
        usuario = usuarioRepository.save(usuario);

        // Crear estudiante
        Estudiante estudiante = new Estudiante();
        estudiante.setNombre(request.getNombre());
        estudiante.setApellido(request.getApellido());
        estudiante.setFechaNacimiento(request.getFechaNacimiento());
        estudiante.setDni(request.getDni());
        estudiante.setCorreo(request.getCorreo() != null ? request.getCorreo() : request.getEmail());
        estudiante.setTelefono(request.getTelefono());
        estudiante.setEstadoMatricula(request.getEstadoMatricula() != null ? request.getEstadoMatricula() : "inactivo");
        estudiante.setIdContra(request.getIdContra());
        estudiante.setFechaRegistro(request.getFechaRegistro() != null ? request.getFechaRegistro() : LocalDate.now());
        estudiante.setUsuario(usuario);

        // Asignar academia si se proporciona
        if (request.getAcademiaId() != null) {
            Academia academia = academiaRepository.findById(request.getAcademiaId())
                    .orElseThrow(() -> new RuntimeException("Academia no encontrada"));
            estudiante.setAcademia(academia);
        } else {
            // Asignar academia por defecto (ID 1)
            Academia academia = academiaRepository.findById(1L)
                    .orElseThrow(() -> new RuntimeException("Academia por defecto no encontrada"));
            estudiante.setAcademia(academia);
        }

        estudiante = estudianteRepository.save(estudiante);
        return mapToResponse(estudiante);
    }

    @Transactional(readOnly = true)
    public List<EstudianteResponse> obtenerTodosLosEstudiantes() {
        return estudianteRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EstudianteResponse obtenerEstudiantePorId(Long id) {
        Estudiante estudiante = estudianteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));
        return mapToResponse(estudiante);
    }

    @Transactional
    public EstudianteResponse actualizarEstudiante(Long id, EstudianteRequest request) {
        Estudiante estudiante = estudianteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));

        // Actualizar datos del estudiante
        estudiante.setNombre(request.getNombre());
        estudiante.setApellido(request.getApellido());
        estudiante.setFechaNacimiento(request.getFechaNacimiento());
        estudiante.setDni(request.getDni());
        estudiante.setCorreo(request.getCorreo() != null ? request.getCorreo() : request.getEmail());
        estudiante.setTelefono(request.getTelefono());
        if (request.getEstadoMatricula() != null) {
            estudiante.setEstadoMatricula(request.getEstadoMatricula());
        }
        estudiante.setIdContra(request.getIdContra());
        if (request.getFechaRegistro() != null) {
            estudiante.setFechaRegistro(request.getFechaRegistro());
        }

        // Actualizar academia si se proporciona
        if (request.getAcademiaId() != null) {
            Academia academia = academiaRepository.findById(request.getAcademiaId())
                    .orElseThrow(() -> new RuntimeException("Academia no encontrada"));
            estudiante.setAcademia(academia);
        }

        // Actualizar usuario si se proporciona
        if (estudiante.getUsuario() != null) {
            Usuario usuario = estudiante.getUsuario();
            if (request.getEmail() != null && !request.getEmail().equals(usuario.getEmail())) {
                if (usuarioRepository.existsByEmail(request.getEmail())) {
                    throw new RuntimeException("El email ya está registrado");
                }
                usuario.setEmail(request.getEmail());
            }
            if (request.getUsername() != null && !request.getUsername().equals(usuario.getUsername())) {
                if (usuarioRepository.existsByUsername(request.getUsername())) {
                    throw new RuntimeException("El nombre de usuario ya existe");
                }
                usuario.setUsername(request.getUsername());
            }
            if (request.getPassword() != null && !request.getPassword().isEmpty()) {
                usuario.setPassword(passwordEncoder.encode(request.getPassword()));
            }
            usuarioRepository.save(usuario);
        }

        estudiante = estudianteRepository.save(estudiante);
        return mapToResponse(estudiante);
    }

    @Transactional
    public void eliminarEstudiante(Long id) {
        Estudiante estudiante = estudianteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));
        
        // Eliminar usuario asociado
        if (estudiante.getUsuario() != null) {
            usuarioRepository.delete(estudiante.getUsuario());
        }
        
        estudianteRepository.delete(estudiante);
    }

    private EstudianteResponse mapToResponse(Estudiante estudiante) {
        return EstudianteResponse.builder()
                .id(estudiante.getId())
                .nombre(estudiante.getNombre())
                .apellido(estudiante.getApellido())
                .fechaNacimiento(estudiante.getFechaNacimiento())
                .dni(estudiante.getDni())
                .correo(estudiante.getCorreo())
                .telefono(estudiante.getTelefono())
                .estadoMatricula(estudiante.getEstadoMatricula())
                .idContra(estudiante.getIdContra())
                .fechaRegistro(estudiante.getFechaRegistro())
                .academiaId(estudiante.getAcademia() != null ? estudiante.getAcademia().getId() : null)
                .academiaNombre(estudiante.getAcademia() != null ? estudiante.getAcademia().getNombre() : null)
                .usuarioId(estudiante.getUsuario() != null ? estudiante.getUsuario().getId() : null)
                .username(estudiante.getUsuario() != null ? estudiante.getUsuario().getUsername() : null)
                .email(estudiante.getUsuario() != null ? estudiante.getUsuario().getEmail() : null)
                .build();
    }
}

