package br.com.medtechprev.api.services;

import br.com.medtechprev.api.dtos.response.AuditLogResponseDTO;
import br.com.medtechprev.api.models.AuditLog;
import br.com.medtechprev.api.models.Usuario;
import br.com.medtechprev.api.repositories.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void registrarLog(Usuario usuario, String tipoEvento, String tituloAcao, String descricao) {
        AuditLog log = AuditLog.builder()
                .usuario(usuario)
                .tipoEvento(tipoEvento)
                .tituloAcao(tituloAcao)
                .descricao(descricao)
                .build();
        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponseDTO> buscarLogsRecentes() {
        return auditLogRepository.findTop20ByOrderByDataHoraDesc()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    private AuditLogResponseDTO mapToResponseDTO(AuditLog log) {
        return AuditLogResponseDTO.builder()
                .id(log.getId())
                .horaFormatada(log.getDataHora().format(DateTimeFormatter.ofPattern("HH:mm:ss")))
                .dataHora(log.getDataHora())
                .tituloAcao(log.getTituloAcao())
                .descricao(log.getDescricao())
                .tipoEvento(log.getTipoEvento())
                .usuarioEmail(log.getUsuario() != null ? log.getUsuario().getEmail() : "SISTEMA")
                .build();
    }
}
