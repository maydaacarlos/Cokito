package com.example.cokito.service;

import com.example.cokito.dto.request.LoginRequest;
import com.example.cokito.dto.request.RegisterRequest;
import com.example.cokito.dto.response.JwtResponse;
import com.example.cokito.model.entity.Usuario;
import com.example.cokito.repository.UsuarioRepository;
import com.example.cokito.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public JwtResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Credenciales inválidas", e);
        }

        final UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        final Usuario usuario = usuarioRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("rol", usuario.getRol().name());
        extraClaims.put("email", usuario.getEmail());
        extraClaims.put("id", usuario.getId());

        final String jwt = jwtUtil.generateToken(userDetails, extraClaims);
        final String refreshToken = jwtUtil.generateRefreshToken(userDetails);

        return JwtResponse.builder()
                .token(jwt)
                .refreshToken(refreshToken)
                .type("Bearer")
                .username(userDetails.getUsername())
                .rol(usuario.getRol().name())
                .email(usuario.getEmail())
                .build();
    }

    @Transactional
    public Usuario register(RegisterRequest request) {
        if (usuarioRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("El nombre de usuario ya existe");
        }
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(request.getUsername());
        usuario.setEmail(request.getEmail());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setRol(Usuario.Rol.valueOf(request.getRol().toLowerCase()));
        usuario.setEnabled(true);

        return usuarioRepository.save(usuario);
    }

    public JwtResponse refreshToken(String refreshToken) {
        try {
            String username = jwtUtil.extractUsername(refreshToken);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            Usuario usuario = usuarioRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

            if (jwtUtil.validateToken(refreshToken, userDetails)) {
                Map<String, Object> extraClaims = new HashMap<>();
                extraClaims.put("rol", usuario.getRol().name());
                extraClaims.put("email", usuario.getEmail());
                extraClaims.put("id", usuario.getId());

                final String newToken = jwtUtil.generateToken(userDetails, extraClaims);
                final String newRefreshToken = jwtUtil.generateRefreshToken(userDetails);

                return JwtResponse.builder()
                        .token(newToken)
                        .refreshToken(newRefreshToken)
                        .type("Bearer")
                        .username(userDetails.getUsername())
                        .rol(usuario.getRol().name())
                        .email(usuario.getEmail())
                        .build();
            } else {
                throw new RuntimeException("Token de refresco inválido");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error al refrescar el token: " + e.getMessage());
        }
    }
}

