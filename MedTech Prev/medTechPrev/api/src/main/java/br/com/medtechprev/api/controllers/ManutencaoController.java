package br.com.medtechprev.api.controllers;
import br.com.medtechprev.api.dto.ManutencaoDTO;
import br.com.medtechprev.api.dto.LaudoTecnicoDTO;
import br.com.medtechprev.api.model.Manutencao;
import br.com.medtechprev.api.service.ManutencaoService;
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
    public ResponseEntity<List<Manutencao>> listarTodas(){
        return ReponseEntity.ok(manutencaoService.listarTodas());
    }

    @PostMapping
    public ResponseEntity<Manutencao> registrarPreventiva(@Valid @RequestBody ManutencaoDTO dto){
       Manutencao novaManutencao = manutencaoService.registrarPreventiva(dto);
       return ResponseEntity.status(HttpStatus.CREATED).body(novaManutencao);
    }

    @GetMapping
    public ResponseEntity<LaudoTecnicoDTO> buscarLaudoPorHash(@PathVariable String hashSha256){
        LaudoTecnicoDTO laudo = manutencaoService.gerarLaudoPorHash(hashSha256);
        return ResponseEntity.ok(laudo);
    }

    @GetMapping
    public ResponseEntity<List<Manutencao>> ListarHistoricoPorEquipamento(@PathVariable Long equipamentoId){
        List<Manutencao> historico = manutencaoService.buscarHistoricoPorEquipamento(equipamentoId);
        return ResponseEntity.ok(historico);
    }
}
