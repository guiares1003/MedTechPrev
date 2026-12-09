package br.com.medtechprev.api.controllers;

import br.com.medtechprev.api.dtos.response.AuditLogResponseDTO;
import br.com.medtechprev.api.services.AuditLogService;
import br.com.medtechprev.api.services.ExcelExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/relatorios")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class RelatorioController {

    private final AuditLogService auditLogService;
    private final ExcelExportService excelExportService;

    @GetMapping("/auditoria/logs")
    public ResponseEntity<List<AuditLogResponseDTO>> listarLogsRecentes() {
        return ResponseEntity.ok(auditLogService.buscarLogsRecentes());
    }

    @GetMapping("/excel")
    public ResponseEntity<byte[]> exportarPlanilhaSemestral() {
        byte[] arquivoBytes = excelExportService.gerarRelatorioExcelSemestral();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=TI_Preventivas_Semestral_2026.csv")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(arquivoBytes);
    }
}