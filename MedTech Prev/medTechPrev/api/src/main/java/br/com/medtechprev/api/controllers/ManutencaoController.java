package br.com.medtechprev.api.controllers;

import br.com.medtechprev.api.dtos.request.ManutencaoExecutionRequestDTO;
import br.com.medtechprev.api.dtos.response.LaudoTecnicoResponseDTO;
import br.com.medtechprev.api.dtos.response.ManutencaoResponseDTO;
import br.com.medtechprev.api.services.ManutencaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/manutencoes")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ManutencaoController {

    private final ManutencaoService manutencaoService;

    @GetMapping
    public ResponseEntity<List<ManutencaoResponseDTO>> listarTodas() {
        return ResponseEntity.ok(manutencaoService.listarTodas());
    }

    @PostMapping("/executar")
    public ResponseEntity<ManutencaoResponseDTO> executar(@Valid @RequestBody ManutencaoExecutionRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(manutencaoService.executarPreventiva(dto));
    }

    @GetMapping("/laudo/{patrimonio}")
    public ResponseEntity<LaudoTecnicoResponseDTO> buscarLaudo(@PathVariable String patrimonio) {
        return ResponseEntity.ok(manutencaoService.buscarLaudoPorPatrimonio(patrimonio));
    }
}