package br.com.medtechprev.api.services;

import br.com.medtechprev.api.dtos.request.EquipamentoCreateRequestDTO;
import br.com.medtechprev.api.dtos.response.EquipamentoResponseDTO;
import br.com.medtechprev.api.exceptions.BusinessRuleException;
import br.com.medtechprev.api.exceptions.ResourceNotFoundException;
import br.com.medtechprev.api.models.Equipamento;
import br.com.medtechprev.api.models.ManutencaoPreventiva;
import br.com.medtechprev.api.models.enums.CategoriaEquipamentoEnum;
import br.com.medtechprev.api.models.enums.PeriodicidadeEnum;
import br.com.medtechprev.api.models.enums.StatusPReventivaEnum;
import br.com.medtechprev.api.repositories.EquipamentoRepository;
import br.com.medtechprev.api.repositories.ManutencaoPreventivaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class EquipamentoService {

    private final EquipamentoRepository equipamentoRepository;
    private final ManutencaoPreventivaRepository manutencaoRepository;
    private final AuditLogService auditLogService;
    private final PlanilhaSyncService planilhaSyncService;

    private static final Pattern PADRAO_DATA_PLANILHA = Pattern.compile("Última preventiva planilha:\\s*(\\d{2}/\\d{2}/\\d{4})");
    private static final DateTimeFormatter DATA_PLANILHA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Transactional(readOnly = true)
    public List<EquipamentoResponseDTO> listarTodos() {
        return equipamentoRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public EquipamentoResponseDTO buscarPorPatrimonio(String patrimonio) {
        Equipamento eq = equipamentoRepository.findByPatrimonio(patrimonio)
                .orElseThrow(() -> new ResourceNotFoundException("Equipamento não encontrado para o patrimônio: #" + patrimonio));
        return mapToResponseDTO(eq);
    }

    @Transactional
    public EquipamentoResponseDTO cadastrarEquipamento(EquipamentoCreateRequestDTO dto) {
        if (equipamentoRepository.findByPatrimonio(dto.getPatrimonio()).isPresent()) {
            throw new BusinessRuleException("Já existe um equipamento cadastrado com o patrimônio #" + dto.getPatrimonio());
        }

        String nsLimpo = (dto.getNumeroSerie() == null || dto.getNumeroSerie().isBlank())
                ? null
                : dto.getNumeroSerie().trim();

        Equipamento equipamento = Equipamento.builder()
                .patrimonio(dto.getPatrimonio().trim())
                .numeroSerie(nsLimpo)
                .modelo(dto.getModelo())
                .categoria(CategoriaEquipamentoEnum.fromCodigo(dto.getCategoria()))
                .fabricante(dto.getFabricante())
                .setorHospitalar(dto.getSetorHospitalar())
                .ipHostname(dto.getIpHostname() != null && !dto.getIpHostname().isBlank() ? dto.getIpHostname() : "DHCP / Dinâmico")
                .periodicidade(PeriodicidadeEnum.fromDescricao(dto.getPeriodicidade()))
                .statusPreventiva(StatusPReventivaEnum.PENDENTE)
                .statusAtivo(true)
                .descricaoAlocacao(dto.getDescricaoAlocacao())
                .build();

        equipamentoRepository.save(equipamento);
        planilhaSyncService.registrarNovoEquipamentoNaPlanilha(equipamento);

        auditLogService.registrarLog(null, "info", "Equipamento Mapeado",
                "Novo ativo #" + equipamento.getPatrimonio() + " (" + equipamento.getModelo() + ") cadastrado.");

        return mapToResponseDTO(equipamento);
    }

    @Transactional
    public void excluirEquipamento(String patrimonio) {
        Equipamento eq = equipamentoRepository.findByPatrimonio(patrimonio.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Equipamento não encontrado com o patrimônio #" + patrimonio));

        // Remove manutenções/checklists vinculados antes de excluir o equipamento
        List<ManutencaoPreventiva> manutencoesVinculadas = manutencaoRepository.findAll()
                .stream()
                .filter(m -> m.getEquipamento() != null && m.getEquipamento().getId().equals(eq.getId()))
                .toList();

        if (!manutencoesVinculadas.isEmpty()) {
            manutencaoRepository.deleteAll(manutencoesVinculadas);
        }

        String modeloExcluido = eq.getModelo();
        String patExcluido = eq.getPatrimonio();

        equipamentoRepository.delete(eq);
        planilhaSyncService.removerEquipamentoDaPlanilha(patExcluido);

        auditLogService.registrarLog(null, "warning", "Equipamento Excluído",
                "Ativo #" + patExcluido + " (" + modeloExcluido + ") removido permanentemente do sistema.");
    }

    @Transactional
    public void alternarStatusAtivo(String patrimonio) {
        Equipamento eq = equipamentoRepository.findByPatrimonio(patrimonio)
                .orElseThrow(() -> new ResourceNotFoundException("Equipamento não encontrado com o patrimônio #" + patrimonio));

        eq.setStatusAtivo(!eq.getStatusAtivo());
        equipamentoRepository.save(eq);

        auditLogService.registrarLog(null, "warning", "Status de Ativo Alterado",
                "Status do equipamento #" + patrimonio + " alterado para: " + (eq.getStatusAtivo() ? "Ativo" : "Inativo"));
    }

    @Transactional(readOnly = true)
    public Map<String, Long> obterMetricasKPI() {
        Map<String, Long> kpis = new HashMap<>();
        kpis.put("total", equipamentoRepository.count());
        kpis.put("concluidos", equipamentoRepository.countByStatusPreventiva(StatusPReventivaEnum.CONCLUIDO));
        kpis.put("pendentes", equipamentoRepository.countByStatusPreventiva(StatusPReventivaEnum.PENDENTE));
        kpis.put("atrasados", equipamentoRepository.countByStatusPreventiva(StatusPReventivaEnum.ATRASADO));
        return kpis;
    }

    public EquipamentoResponseDTO mapToResponseDTO(Equipamento eq) {
        var ultimaManutencao = manutencaoRepository.findTopByEquipamentoPatrimonioOrderByDataExecucaoDesc(eq.getPatrimonio());

        LocalDateTime dataUltima = ultimaManutencao
                .map(ManutencaoPreventiva::getDataExecucao)
                .orElseGet(() -> extrairDataHistoricaPlanilha(eq.getDescricaoAlocacao()));

        return EquipamentoResponseDTO.builder()
                .id(eq.getId())
                .patrimonio(eq.getPatrimonio())
                .numeroSerie(eq.getNumeroSerie())
                .modelo(eq.getModelo())
                .categoria(eq.getCategoria().getDescricao())
                .fabricante(eq.getFabricante())
                .setorHospitalar(eq.getSetorHospitalar())
                .ipHostname(eq.getIpHostname())
                .periodicidade(eq.getPeriodicidade() != null ? eq.getPeriodicidade().getDescricao() : "Semestral")
                .statusPreventiva(eq.getStatusPreventiva().getCodigo())
                .statusAtivo(eq.getStatusAtivo())
                .descricaoAlocacao(eq.getDescricaoAlocacao())
                .dataUltimaPreventiva(dataUltima)
                .tecnicoUltimaPreventiva(ultimaManutencao.map(m -> m.getUsuario().getNomeCompleto()).orElse("Planilha Oficial"))
                .build();
    }

    private LocalDateTime extrairDataHistoricaPlanilha(String descricaoAlocacao) {
        if (descricaoAlocacao == null || descricaoAlocacao.isBlank()) return null;
        Matcher matcher = PADRAO_DATA_PLANILHA.matcher(descricaoAlocacao);
        if (matcher.find()) {
            try {
                return LocalDate.parse(matcher.group(1), DATA_PLANILHA_FMT).atStartOfDay();
            } catch (Exception ignored) {
            }
        }
        return null;
    }
}