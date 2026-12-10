package br.com.medtechprev.api.controllers;

import br.com.medtechprev.api.dtos.request.ServicoCreateRequestDTO;
import br.com.medtechprev.api.dtos.response.ServicoResponseDTO;
import br.com.medtechprev.api.services.ServicoChecklistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/servicos-checklist")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ServicoChecklistController {

    private final ServicoChecklistService servicoChecklistService;

    @GetMapping
    public ResponseEntity<List<ServicoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(servicoChecklistService.listarTodosServicos());
    }

    @GetMapping("/ativos")
    public ResponseEntity<List<ServicoResponseDTO>> listarAtivos() {
        return ResponseEntity.ok(servicoChecklistService.listarServicosAtivos());
    }

    @PostMapping
    public ResponseEntity<ServicoResponseDTO> cadastrar(@Valid @RequestBody ServicoCreateRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicoChecklistService.cadastrarServico(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServicoResponseDTO> atualizar(@PathVariable Long id, @Valid @RequestBody ServicoCreateRequestDTO dto) {
        return ResponseEntity.ok(servicoChecklistService.atualizarServico(id, dto));
    }

    @PutMapping("/reordenar")
    public ResponseEntity<Void> reordenar(@RequestBody List<Long> idsOrdenados) {
        servicoChecklistService.reordenarServicos(idsOrdenados);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> alternarStatus(@PathVariable Long id) {
        servicoChecklistService.alternarStatusServico(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        servicoChecklistService.excluirServico(id);
        return ResponseEntity.noContent().build();
    }
}