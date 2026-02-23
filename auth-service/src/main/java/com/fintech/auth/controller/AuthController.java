package com.fintech.auth.controller;

import com.fintech.auth.dto.AuthResponseDTO;
import com.fintech.auth.dto.LoginRequestDTO;
import com.fintech.auth.dto.RegisterRequestDTO;
import com.fintech.auth.model.User;
import com.fintech.auth.repository.UserRepository;
import com.fintech.auth.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Autenticação e registro de usuários")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/register")
    @Operation(summary = "Registrar novo usuário")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequestDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Nome de usuário já existe"));
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email já cadastrado"));
        }

        User user = User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .build();

        user = userRepository.save(user);

        String token = jwtService.generateToken(user.getId(), user.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(
                AuthResponseDTO.builder()
                        .token(token)
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .build()
        );
    }

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuário")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO dto) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword()));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Credenciais inválidas"));
        }

        User user = userRepository.findByUsername(dto.getUsername()).orElseThrow();
        String token = jwtService.generateToken(user.getId(), user.getUsername());

        return ResponseEntity.ok(
                AuthResponseDTO.builder()
                        .token(token)
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .build()
        );
    }

    @GetMapping("/validate")
    @Operation(summary = "Validar token JWT")
    public ResponseEntity<?> validate(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("valid", false));
        }
        String token = authHeader.substring(7);
        if (jwtService.validateToken(token)) {
            return ResponseEntity.ok(Map.of(
                    "valid", true,
                    "username", jwtService.extractUsername(token),
                    "userId", jwtService.extractUserId(token)
            ));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("valid", false));
    }
}
