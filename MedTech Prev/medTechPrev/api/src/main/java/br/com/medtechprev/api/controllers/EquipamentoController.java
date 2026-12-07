package br.com.medtechprev.api.controllers;

import br.com.medtechprev.api.dto.EquipamentoDTO;
import br.com.medtechprev.api.model.Equipamento;
import br.com.medtechprev.api.service.EquipamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/equipamentos")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class EquipamentoController {
    private final EquipamentoService equipamentoService;

    @GetMapping
    public ResponseEntity<List<Equipamento>> listarTodos(){
        List<Equipamento> equipamentos = equipamentoService.listarTodos();
        return ResponseEntity.ok(equipamentos);
    }

    @GetMapping
    public ResponseEntity<Equipamento> buscarPorId(@pathVariable Long id){
        Equipamento equipamento = equipamentoService.buscarPorId(id);
        return ResponseEntity.ok(equipamento);
    }

    @GetMapping
    public ResponseEntity<Equipamento> buscarPorPatrimonio(@PathVariable String patrimonio){
        Equipamento equipamento = equipamentoService.buscarPorPatrimonio(patrimonio);
        return ResponseEntity.ok(equipamento);
    }

    @PostMapping
    public ResponseEntity<Equipamento> cadastrar(@Valid @RequestBody EquipamentoDTO dto){
        Equipamento novoEquipamento = equipamentoService.salvar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoEquipamento);
    }

    @PutMapping
    public ResponseEntity<Equipamento> atualizar(@PathVariable Long id, @Valid @RequestBody EquipamentoDTO dto){
        Equipamento equipamentoAtualizado = equipamentoService.atualizar(id, dto);
        return ResponseEntity.ok(equipamentoAtualizado);
    }

    @PatchMapping
    public ResponseEntity<Void> alterarStatus(@PathVariable Long id, @RequestParam String novoStatus){
        equipamentoService.alterarStatus(id, novoStatus);
        return ResponseEntity.noContent().build();
    }

}
