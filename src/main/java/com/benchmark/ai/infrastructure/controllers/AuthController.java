package com.benchmark.ai.infrastructure.controllers;

import com.benchmark.ai.infrastructure.models.Usuario;
import com.benchmark.ai.infrastructure.repositories.UsuarioRepository;
import com.benchmark.ai.infrastructure.services.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins= "http://localhost:4200")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final EmailService emailService;

    @Autowired
    public AuthController(UsuarioRepository usuarioRepository, EmailService emailService) {
        this.usuarioRepository = usuarioRepository;
        this.emailService = emailService;
    }

    @PostMapping("/request-access")
    public ResponseEntity<?> requestAccess(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        if (email == null || email.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Email es requerido"));
        }

        Usuario usuario = usuarioRepository.findByEmail(email).orElse(new Usuario());
        if (usuario.getUsuarioId() == null) {
            usuario.setEmail(email);
            usuario.setOrigen("ORGANICO");

            String token = UUID.randomUUID().toString();
            usuario.setTokenActivacion(token);
            usuario.setActivo(false);
            usuarioRepository.save(usuario);

            emailService.sendActivationLink(email, token);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Enlace de activación enviado",
                    "requiereActivacion", true,
                    "usuarioId", usuario.getUsuarioId()
            ));
        } else {
            // Usuario ya registrado, concedemos acceso inmediato
            usuario.setActivo(true);
            usuario.setTokenActivacion(null);
            usuarioRepository.save(usuario);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Acceso concedido para usuario registrado",
                    "requiereActivacion", false,
                    "usuarioId", usuario.getUsuarioId(),
                    "email", usuario.getEmail()
            ));
        }
    }

    @GetMapping("/verify")
    public ResponseEntity<?> verifyToken(@RequestParam("token") String token) {
        Optional<Usuario> userOpt = usuarioRepository.findByTokenActivacion(token);
        if (userOpt.isPresent()) {
            Usuario usuario = userOpt.get();
            usuario.setActivo(true);
            usuario.setTokenActivacion(null); // Consumir el token
            usuarioRepository.save(usuario);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Cuenta activada exitosamente",
                    "usuarioId", usuario.getUsuarioId(),
                    "email", usuario.getEmail()
            ));
        } else {
            return ResponseEntity.status(401).body(Map.of("mensaje", "Token inválido o expirado"));
        }
    }

    @PostMapping("/schedule-call")
    public ResponseEntity<?> scheduleCall(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        String day = payload.get("day");
        String slot = payload.get("slot");

        if (email == null || email.trim().isEmpty() || day == null || slot == null) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Email, day y slot son requeridos"));
        }

        emailService.sendBookingConfirmation(email, day, slot);

        return ResponseEntity.ok(Map.of("mensaje", "Llamada programada exitosamente"));
    }
}
