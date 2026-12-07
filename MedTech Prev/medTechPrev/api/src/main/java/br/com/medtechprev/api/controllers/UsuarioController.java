package br.com.medtechprev.api.controllers;
import br.com.medtechprev.api.dto.UsuarioResponseDTO;
import br.com.medtechprev.api.dto.UsuarioUpdateDTO;
import br.com.medtechprev.api.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos(){
     List<UsuarioResponseDTO> usuario = usuarioService.listarTodos();
     return ReponseEntity.ok(usuario);
    }

    @GetMapping
    public ResponseEntity<UsuarioResponseDTO>


}
