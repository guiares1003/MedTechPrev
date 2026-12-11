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
import br.com.medtechprev.api.utils.SHA256GeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final PlanilhaSyncService planilhaSyncService;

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
        String cicloAtual = agora.getYear() + "/" + (agora.getMonthValue() <= 6 ? "1" : "2");

        String hashCalculado = SHA256GeneratorUtil.gerarHashSha256(
                equipamento.getPatrimonio(),
                tecnico.getMatricula(),
                agora.toString()
        );

        ManutencaoPreventiva manutencao = ManutencaoPreventiva.builder()
                .equipamento(equipamento)
                .usuario(tecnico)
                .cicloSemestral(cicloAtual)
                .dataExecucao(agora)
                .statusSemestral(StatusPReventivaEnum.CONCLUIDO)
                .parecerGeral(dto.getParecerGeral())
                .statusExcelSync(true)
                .hashLaudoSha256(hashCalculado)
                .itens(new ArrayList<>())
                .build();

        for (var itemDto : dto.getItens()) {
            ItemManutencaoExecutado itemExecutado = ItemManutencaoExecutado.builder()
                    .manutencao(manutencao)
                    .nomeServico(itemDto.getNomeServico())
                    .executado(ExecucaoServicoEnum.fromDescricao(itemDto.getExecutado()))
                    .periodoAplicado(PeriodicidadeEnum.fromDescricao(itemDto.getPeriodo()))
                    .situacao(SituacaoServicoEnum.fromDescricao(itemDto.getSituacao()))
                    .observacaoItem(itemDto.getObservacao())
                    .build();

            manutencao.getItens().add(itemExecutado);
        }

        equipamento.setStatusPreventiva(StatusPReventivaEnum.CONCLUIDO);
        equipamentoRepository.save(equipamento);

        ManutencaoPreventiva salva = manutencaoRepository.save(manutencao);

        // Atualiza imediatamente a data na planilha oficial (ex: coluna dez/26)
        planilhaSyncService.registrarPreventivaNaPlanilha(equipamento.getPatrimonio(), agora.toLocalDate());

        auditLogService.registrarLog(tecnico, "success", "Preventiva Concluída",
                "Checklist do equipamento #" + equipamento.getPatrimonio() + " (" + equipamento.getModelo() + ") finalizado e sincronizado com a planilha.");

        return mapToResponseDTO(salva);
    }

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

    @Transactional(readOnly = true)
    public List<ManutencaoResponseDTO> listarTodas() {
        return manutencaoRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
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