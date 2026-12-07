package br.com.medtechprev.api.controllers;
import br.com.medtechprev.api.dto.ServicoChecklistDTO;
import br.com.medtechprev.api.model.ServicoChecklist;
import br.com.medtechprev.api.service.ServicoChecklistService;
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
    private final ServicoChecklistService servicoService;

    @GetMapping
    public ResponseEntity<List<ServicoCheckList>> listarTodos(){
        return ResponseEntity.ok(servicoService.listarTodos());
    }

    @GetMapping
    public ResponseEntity<List<ServicoChecklist>> ListarApenasAtivos(){
        return ResponseEntity.ok(servicoService.listarApenasAtivos());
    }

    @PostMapping
    public ResponseEntity<ServicoChecklist> cadastrar(@Valid @RequestBody ServicoChecklistDTO dto){
        ServicoChecklist novoServico = servicoService.salvar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoServico);
    }

    @PutMapping
    public ResponseEntity<ServicoCheckList> atualizar(@PathVariable Long id, @Valid @RequestBody ServicoChecklist dto){
        ServicoChecklist servicoAtualizado = servicoService.atualizar(id, dto);
        return ResponseEntity.ok(servicoAtualizado);
    }

    @PatchMapping
    public ResponseEntity<Void> alterarStatus(@PatchVariable Long id){
        servicoService.alternarStatusAtivo(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> deletar(@PathVariable Long id){
        servicoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}


