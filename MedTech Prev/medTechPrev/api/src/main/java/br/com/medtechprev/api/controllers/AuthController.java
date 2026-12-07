package br.com.medtechprev.api.controllers;
import br.com.medtechprev.api.dto.LoginDTO;
import br.com.medtechprev.api.dto.TokenResponseDTO;
import br.com.medtechprev.api.dto.UsuarioRegistroDTO;
import br.com.medtechprev.api.dto.UsuarioResponseDTO;
import br.com.medtechprev.api.service.AuthService;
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

    private final AuthService authService;

    @PostMapping
    public ResponseEntity<TokenResponseDTO> autenticar(@Valid @RequestBody LoginDTO loginDTO){
        TokenResponseDTO tokenResponse = authService.autenticar(loginDTO);
        return ResponseEntity.ok(tokenResponse);
    }

    @PostMapping
    public ResponseEntity<UsuarioReponseDTO> registrar(@Valid @RequestBody UsuarioRegistroDTO registroDTO){
        UsuarioResponseDTO usuarioCriado = authService.registrarOperador(registroDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioCriado);
    }

    @GetMapping
    public ResponseEntity<UsuarioResponseDTO> obterUsuarioAutenticado(@RequestHeader("Authorization") String token){
        UsuarioResponseDTO usuario = authservice.obterPerfilPorToken(token);
        return ResponseEntity.ok(usuario);
    }
}
