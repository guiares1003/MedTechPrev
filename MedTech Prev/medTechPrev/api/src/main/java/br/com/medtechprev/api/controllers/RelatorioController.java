package br.com.medtechprev.api.controllers;

import br.com.medtechprev.api.model.LogAuditoria;
import br.com.medtechprev.api.service.RelatorioService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/relatorios")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class RelatorioController {
    private final RelatorioService relatorioService;

    @GetMapping
    public ResponseEntity<InputStreamResource> exportarPlanilhaSemestral(){
        ByteArrayInputStream stream = relatorioService.gerarPlanilhaExcelSemestral();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "Attachment; filename=TI_PREVENTIVAS_SEMESTRAIS_2026.xlsx");

        return ResponseEntity.ok().headers(headers).contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spredsheetml.sheet")).body(new InputStreamResource(stream));
    }

    @GetMapping
    public ResponseEntity> obterStatusSincronizacao(){
        Map<String, Object> statusSync = relatorioService.obterStatusSincronizacaoExcel();
        return ResponseEntity.ok(statusSync);
    }

    public ResponseEntity<List<LogAuditoria>> listarLogsAuditoria(@RequestParam(defaultValue = "10") int limite){
        List<LogAuditoria> logs = relatorioService.buscarUltimosLogs(Limite);
        return ResponseEntity.ok(logs);
    }


}
