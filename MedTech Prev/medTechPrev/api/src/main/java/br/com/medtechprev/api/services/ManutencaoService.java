package br.com.medtechprev.api.services;

import br.com.medtechprev.api.dtos.request.ManutencaoExecutionRequestDTO;
import br.com.medtechprev.api.dtos.response.LaudoTecnicoResponseDTO;
import br.com.medtechprev.api.dtos.response.ManutencaoResponseDTO;
import br.com.medtechprev.api.exceptions.BusinessRuleException;
import br.com.medtechprev.api.exceptions.ResourceNotFoundException;
import br.com.medtechprev.api.models.Equipamento;
import br.com.medtechprev.api.models.ItemManutencaoExecutado;
import br.com.medtechprev.api.models.ManutencaoPreventiva;
import br.com.medtechprev.api.models.Usuario;
import br.com.medtechprev.api.models.enums.ExecucaoServicoEnum;
import br.com.medtechprev.api.models.enums.PeriodicidadeEnum;
import br.com.medtechprev.api.models.enums.SituacaoServicoEnum;
import br.com.medtechprev.api.models.enums.StatusPReventivaEnum;
import br.com.medtechprev.api.repositories.EquipamentoRepository;
import br.com.medtechprev.api.repositories.ManutencaoPreventivaRepository;
import br.com.medtechprev.api.repositories.UsuarioRepoistory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ManutencaoService {

    private final ManutencaoPreventivaRepository manutencaoRepository;
    private final EquipamentoRepository equipamentoRepository;
    private final UsuarioRepoistory usuarioRepository;
    private final AuditLogService auditLogService;

    /**
     * Executa o checklist de manutenção preventiva, gera laudo com assinatura Hash e sincroniza.
     */
    @Transactional
    public ManutencaoResponseDTO executarPreventiva(ManutencaoExecutionRequestDTO dto) {
        Equipamento equipamento = equipamentoRepository.findByPatrimonio(dto.getPatrimonio())
                .orElseThrow(() -> new ResourceNotFoundException("Equipamento não encontrado com o patrimônio #" + dto.getPatrimonio()));

        if (!equipamento.getStatusAtivo()) {
            throw new BusinessRuleException("Não é possível registrar preventiva para um equipamento inativo no inventário.");
        }

        Usuario tecnico = usuarioRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Técnico responsável não encontrado no sistema."));

        LocalDateTime agora = LocalDateTime.now();
        String hashCalculado = gerarHashLaudoSha256(equipamento.getPatrimonio(), tecnico.getMatricula(), agora.toString());

        ManutencaoPreventiva manutencao = ManutencaoPreventiva.builder()
                .equipamento(equipamento)
                .usuario(tecnico)
                .cicloSemestral("2026/1")
                .dataExecucao(agora)
                .statusSemestral(StatusPReventivaEnum.CONCLUIDO)
                .parecerGeral(dto.getParecerGeral())
                .statusExcelSync(true)
                .hashLaudoSha256(hashCalculado)
                .itens(new ArrayList<>())
                .build();

        // Processa cada item do checklist submetido
        for (var itemDto : dto.getItens()) {
            ItemManutencaoExecutado itemExecutado = ItemManutencaoExecutado.builder()
                    .manutencao(manutencao)
                    .nomeServico(itemDto.getNomeServico())
                    .executado(ExecucaoServicoEnum.valueOf(itemDto.getExecutado().replace(" ", "_").toUpperCase()))
                    .periodoAplicado(PeriodicidadeEnum.valueOf(itemDto.getPeriodo().toUpperCase()))
                    .situacao(SituacaoServicoEnum.valueOf(itemDto.getSituacao().replace(" ", "_").toUpperCase()))
                    .observacaoItem(itemDto.getObservacao())
                    .build();

            manutencao.getItens().add(itemExecutado);
        }

        // Atualiza o status do equipamento no inventário
        equipamento.setStatusPreventiva(StatusPReventivaEnum.CONCLUIDO);
        equipamentoRepository.save(equipamento);

        ManutencaoPreventiva salva = manutencaoRepository.save(manutencao);

        auditLogService.registrarLog(tecnico, "success", "Preventiva Concluída",
                "Checklist do equipamento #" + equipamento.getPatrimonio() + " (" + equipamento.getModelo() + ") finalizado com sucesso.");

        return mapToResponseDTO(salva);
    }

    /**
     * Consulta os detalhes de um laudo técnico completo por patrimônio.
     */
    @Transactional(readOnly = true)
    public LaudoTecnicoResponseDTO buscarLaudoPorPatrimonio(String patrimonio) {
        ManutencaoPreventiva m = manutencaoRepository.findTopByEquipamentoPatrimonioOrderByDataExecucaoDesc(patrimonio)
                .orElseThrow(() -> new ResourceNotFoundException("Nenhum laudo de preventiva concluído para o patrimônio #" + patrimonio));

        List<LaudoTecnicoResponseDTO.ItemLaudoResponseDTO> itensDTO = m.getItens().stream()
                .map(i -> LaudoTecnicoResponseDTO.ItemLaudoResponseDTO.builder()
                        .nomeServico(i.getNomeServico())
                        .executado(i.getExecutado().getDescricao())
                        .periodo(i.getPeriodoAplicado() != null ? i.getPeriodoAplicado().getDescricao() : "Semestral")
                        .situacao(i.getSituacao().getDescricao())
                        .observacao(i.getObservacaoItem())
                        .build())
                .toList();

        return LaudoTecnicoResponseDTO.builder()
                .patrimonio(m.getEquipamento().getPatrimonio())
                .modeloEquipamento(m.getEquipamento().getModelo())
                .numeroSerie(m.getEquipamento().getNumeroSerie())
                .setorHospitalar(m.getEquipamento().getSetorHospitalar())
                .descricaoAlocacao(m.getEquipamento().getDescricaoAlocacao())
                .dataExecucao(m.getDataExecucao())
                .tecnicoResponsavel(m.getUsuario().getNomeCompleto())
                .statusSemestral(m.getStatusSemestral().getDescricao())
                .parecerGeral(m.getParecerGeral())
                .hashSha256(m.getHashLaudoSha256())
                .itensChecklist(itensDTO)
                .build();
    }

    private String gerarHashLaudoSha256(String patrimonio, String matricula, String timestamp) {
        try {
            String raw = patrimonio + ":" + matricula + ":" + timestamp;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * encodedhash.length);
            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return "hash_default_" + System.currentTimeMillis();
        }
    }

    private ManutencaoResponseDTO mapToResponseDTO(ManutencaoPreventiva m) {
        return ManutencaoResponseDTO.builder()
                .id(m.getId())
                .patrimonioEquipamento(m.getEquipamento().getPatrimonio())
                .modeloEquipamento(m.getEquipamento().getModelo())
                .usuarioId(m.getUsuario().getId())
                .nomeTecnico(m.getUsuario().getNomeCompleto())
                .cicloSemestral(m.getCicloSemestral())
                .dataExecucao(m.getDataExecucao())
                .statusSemestral(m.getStatusSemestral().getDescricao())
                .parecerGeral(m.getParecerGeral())
                .statusExcelSync(m.getStatusExcelSync())
                .hashLaudoSha256(m.getHashLaudoSha256())
                .build();
    }
}
