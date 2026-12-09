package br.com.medtechprev.api.controllers;

import br.com.medtechprev.api.dtos.request.LoginRequestDTO;
import br.com.medtechprev.api.dtos.request.RegisterOperatorRequestDTO;
import br.com.medtechprev.api.dtos.response.TokenResponseDTO;
import br.com.medtechprev.api.services.AuthServices;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AuthController {

    private final AuthServices authService;

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        return ResponseEntity.ok(authService.autenticar(dto));
    }

    @PostMapping("/register")
    public ResponseEntity<TokenResponseDTO> register(@Valid @RequestBody RegisterOperatorRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrarOperador(dto));
    }
}