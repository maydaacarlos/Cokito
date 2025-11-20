package com.example.cokito.service;

import com.example.cokito.dto.request.DocenteRequest;
import com.example.cokito.dto.response.DocenteResponse;
import com.example.cokito.model.entity.Trabajador;
import com.example.cokito.model.entity.Usuario;
import com.example.cokito.repository.TrabajadorRepository;
import com.example.cokito.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DocenteService {

    private final TrabajadorRepository trabajadorRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public DocenteResponse crearDocente(DocenteRequest request) {
        // Validar que solo admin@cokito.com puede crear docentes
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Usuario no autenticado");
        }
        
        String username = authentication.getName();
        Usuario usuarioActual = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        if (!"admin@cokito.com".equals(usuarioActual.getEmail())) {
            throw new RuntimeException("Solo el administrador principal (admin@cokito.com) puede crear docentes");
        }
        
        // Validar que el email y username no existan
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }
        if (usuarioRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("El nombre de usuario ya existe");
        }

        // Validar correo único en trabajadores
        if (trabajadorRepository.findByCorreo(request.getCorreo()).isPresent()) {
            throw new RuntimeException("El correo ya está registrado para otro trabajador");
        }

        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setUsername(request.getUsername());
        usuario.setEmail(request.getEmail());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setRol(Usuario.Rol.docente);
        usuario.setEnabled(true);
        usuario = usuarioRepository.save(usuario);

        // Crear trabajador/docente
        Trabajador trabajador = new Trabajador();
        trabajador.setNombre(request.getNombre());
        trabajador.setCorreo(request.getCorreo());
        trabajador.setTelefono(request.getTelefono());
        trabajador.setEstado(request.getEstado());
        trabajador.setUsuario(usuario);

        trabajador = trabajadorRepository.save(trabajador);
        return mapToResponse(trabajador);
    }

    @Transactional(readOnly = true)
    public List<DocenteResponse> obtenerTodosLosDocentes() {
        return trabajadorRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DocenteResponse obtenerDocentePorId(Long id) {
        Trabajador trabajador = trabajadorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));
        return mapToResponse(trabajador);
    }

    @Transactional
    public DocenteResponse actualizarDocente(Long id, DocenteRequest request) {
        Trabajador trabajador = trabajadorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));

        // Actualizar datos del trabajador
        trabajador.setNombre(request.getNombre());
        trabajador.setCorreo(request.getCorreo());
        trabajador.setTelefono(request.getTelefono());
        trabajador.setEstado(request.getEstado());

        // Asegurar que el docente tenga un usuario asociado
        Usuario usuario = trabajador.getUsuario();
        if (usuario == null) {
            usuario = new Usuario();
            usuario.setRol(Usuario.Rol.docente);
            usuario.setEnabled(true);
        }

        // Actualizar datos del usuario (crea uno nuevo si antes no existía)
        if (request.getEmail() != null &&
                (usuario.getEmail() == null || !request.getEmail().equals(usuario.getEmail()))) {
            if (usuarioRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("El email ya está registrado");
            }
            usuario.setEmail(request.getEmail());
        }

        if (request.getUsername() != null &&
                (usuario.getUsername() == null || !request.getUsername().equals(usuario.getUsername()))) {
            if (usuarioRepository.existsByUsername(request.getUsername())) {
                throw new RuntimeException("El nombre de usuario ya existe");
            }
            usuario.setUsername(request.getUsername());
        }

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        } else if (usuario.getId() == null) {
            throw new RuntimeException("La contraseña es obligatoria para crear el usuario del docente");
        }

        usuario = usuarioRepository.save(usuario);
        trabajador.setUsuario(usuario);

        trabajador = trabajadorRepository.save(trabajador);
        return mapToResponse(trabajador);
    }

    @Transactional
    public void eliminarDocente(Long id) {
        Trabajador trabajador = trabajadorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado"));

        // Guardar referencia al usuario antes de eliminar
        Usuario usuario = trabajador.getUsuario();
        Long usuarioId = usuario != null ? usuario.getId() : null;

        // Eliminar trabajador usando consulta directa para evitar triggers de auditoría
        trabajadorRepository.deleteByIdDirect(id);
        trabajadorRepository.flush();

        // Eliminar usuario asociado si existe
        if (usuarioId != null) {
            usuarioRepository.deleteById(usuarioId);
        }
    }

    private DocenteResponse mapToResponse(Trabajador trabajador) {
        return DocenteResponse.builder()
                .id(trabajador.getId())
                .nombre(trabajador.getNombre())
                .correo(trabajador.getCorreo())
                .telefono(trabajador.getTelefono())
                .estado(trabajador.getEstado())
                .usuarioId(trabajador.getUsuario() != null ? trabajador.getUsuario().getId() : null)
                .username(trabajador.getUsuario() != null ? trabajador.getUsuario().getUsername() : null)
                .email(trabajador.getUsuario() != null ? trabajador.getUsuario().getEmail() : null)
                .build();
    }
}

