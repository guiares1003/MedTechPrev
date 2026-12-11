package br.com.medtechprev.api.controllers;

import br.com.medtechprev.api.dtos.request.EquipamentoCreateRequestDTO;
import br.com.medtechprev.api.dtos.response.EquipamentoResponseDTO;
import br.com.medtechprev.api.services.EquipamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/equipamentos")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class EquipamentoController {

    private final EquipamentoService equipamentoService;

    @GetMapping
    public ResponseEntity<List<EquipamentoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(equipamentoService.listarTodos());
    }

    @GetMapping("/{patrimonio}")
    public ResponseEntity<EquipamentoResponseDTO> buscarPorPatrimonio(@PathVariable String patrimonio) {
        return ResponseEntity.ok(equipamentoService.buscarPorPatrimonio(patrimonio));
    }

    @GetMapping("/kpis")
    public ResponseEntity<Map<String, Long>> obterKpis() {
        return ResponseEntity.ok(equipamentoService.obterMetricasKPI());
    }

    @PostMapping
    public ResponseEntity<EquipamentoResponseDTO> cadastrar(@Valid @RequestBody EquipamentoCreateRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipamentoService.cadastrarEquipamento(dto));
    }

    @PatchMapping("/{patrimonio}/status")
    public ResponseEntity<Void> alternarStatus(@PathVariable String patrimonio) {
        equipamentoService.alternarStatusAtivo(patrimonio);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{patrimonio}")
    public ResponseEntity<Void> excluirEquipamento(@PathVariable String patrimonio) {
        equipamentoService.excluirEquipamento(patrimonio);
        return ResponseEntity.noContent().build();
    }
}