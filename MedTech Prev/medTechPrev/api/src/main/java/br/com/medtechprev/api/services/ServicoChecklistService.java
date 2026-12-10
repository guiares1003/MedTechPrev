package br.com.medtechprev.api.services;

import br.com.medtechprev.api.dtos.request.ServicoCreateRequestDTO;
import br.com.medtechprev.api.dtos.response.ServicoResponseDTO;
import br.com.medtechprev.api.exceptions.BusinessRuleException;
import br.com.medtechprev.api.exceptions.ResourceNotFoundException;
import br.com.medtechprev.api.models.ServicoChecklist;
import br.com.medtechprev.api.models.enums.PeriodicidadeEnum;
import br.com.medtechprev.api.repositories.ServicoChecklistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicoChecklistService {

    private final ServicoChecklistRepository servicoChecklistRepository;
    private final AuditLogService auditLogService;

    private static final Comparator<ServicoChecklist> POR_ORDEM_E_ID = Comparator
            .comparing(ServicoChecklist::getOrdem, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(ServicoChecklist::getId);

    @Transactional(readOnly = true)
    public List<ServicoResponseDTO> listarTodosServicos() {
        return servicoChecklistRepository.findAll()
                .stream()
                .sorted(POR_ORDEM_E_ID)
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ServicoResponseDTO> listarServicosAtivos() {
        return servicoChecklistRepository.findByStatusTrue()
                .stream()
                .sorted(POR_ORDEM_E_ID)
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ServicoChecklist buscarPorId(Long id) {
        return servicoChecklistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Serviço de checklist não encontrado para o ID: " + id));
    }

    @Transactional
    public ServicoResponseDTO cadastrarServico(ServicoCreateRequestDTO dto) {
        if (servicoChecklistRepository.existsByNomeServicoIgnoreCase(dto.getNomeServico())) {
            throw new BusinessRuleException("Já existe um serviço cadastrado com esse nome.");
        }

        boolean statusInicial = dto.getStatus() == null
                || dto.getStatus().equalsIgnoreCase("Ativo")
                || dto.getStatus().equalsIgnoreCase("true");

        int ordemInicial = dto.getOrdem() != null
                ? dto.getOrdem()
                : (int) servicoChecklistRepository.count() + 1;

        ServicoChecklist servico = ServicoChecklist.builder()
                .nomeServico(dto.getNomeServico())
                .categoriaAplicavel(dto.getCategoriaAplicavel())
                .periodicidadePadrao(parsePeriodicidade(dto.getPeriodicidadePadrao()))
                .nivelCriticidade(dto.getNivelCriticidade())
                .orientacoesTecnicas(dto.getOrientacoesTecnicas())
                .ordem(ordemInicial)
                .status(statusInicial)
                .build();

        ServicoChecklist salvo = servicoChecklistRepository.save(servico);

        auditLogService.registrarLog(
                null,
                "CADASTRO_SERVICO",
                "Novo Serviço Cadastrado",
                "Item adicionado ao checklist: " + salvo.getNomeServico()
        );

        return toResponseDTO(salvo);
    }

    @Transactional
    public ServicoResponseDTO atualizarServico(Long id, ServicoCreateRequestDTO dto) {
        ServicoChecklist servico = buscarPorId(id);

        if (!servico.getNomeServico().equalsIgnoreCase(dto.getNomeServico())
                && servicoChecklistRepository.existsByNomeServicoIgnoreCase(dto.getNomeServico())) {
            throw new BusinessRuleException("Já existe outro serviço cadastrado com esse nome.");
        }

        servico.setNomeServico(dto.getNomeServico());
        servico.setCategoriaAplicavel(dto.getCategoriaAplicavel());
        servico.setPeriodicidadePadrao(parsePeriodicidade(dto.getPeriodicidadePadrao()));
        servico.setNivelCriticidade(dto.getNivelCriticidade());
        servico.setOrientacoesTecnicas(dto.getOrientacoesTecnicas());
        if (dto.getOrdem() != null) {
            servico.setOrdem(dto.getOrdem());
        }

        ServicoChecklist atualizado = servicoChecklistRepository.save(servico);

        auditLogService.registrarLog(
                null,
                "EDICAO_SERVICO",
                "Serviço Atualizado",
                "Item atualizado no checklist: " + atualizado.getNomeServico()
        );

        return toResponseDTO(atualizado);
    }

    @Transactional
    public void reordenarServicos(List<Long> idsOrdenados) {
        if (idsOrdenados == null || idsOrdenados.isEmpty()) {
            return;
        }

        for (int i = 0; i < idsOrdenados.size(); i++) {
            Long id = idsOrdenados.get(i);
            int novaOrdem = i + 1;
            servicoChecklistRepository.findById(id).ifPresent(servico -> {
                servico.setOrdem(novaOrdem);
                servicoChecklistRepository.save(servico);
            });
        }

        auditLogService.registrarLog(
                null,
                "REORDENACAO_SERVICO",
                "Ordem do Checklist Atualizada",
                "Sequência dos protocolos do checklist foi reorganizada."
        );
    }

    @Transactional
    public void alternarStatusServico(Long id) {
        ServicoChecklist servico = buscarPorId(id);
        boolean novoStatus = !Boolean.TRUE.equals(servico.getStatus());
        servico.setStatus(novoStatus);
        servicoChecklistRepository.save(servico);

        auditLogService.registrarLog(
                null,
                "ALTERACAO_STATUS_SERVICO",
                "Status de Serviço Alterado",
                "Item '" + servico.getNomeServico() + "' alterado para " + (novoStatus ? "Ativo" : "Inativo")
        );
    }

    @Transactional
    public void excluirServico(Long id) {
        ServicoChecklist servico = buscarPorId(id);
        servicoChecklistRepository.delete(servico);

        auditLogService.registrarLog(
                null,
                "EXCLUSAO_SERVICO",
                "Serviço Removido",
                "Item removido do checklist: " + servico.getNomeServico()
        );
    }

    private PeriodicidadeEnum parsePeriodicidade(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new BusinessRuleException("A periodicidade padrão é obrigatória.");
        }
        String normalizado = Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase();

        for (PeriodicidadeEnum item : PeriodicidadeEnum.values()) {
            if (item.name().equalsIgnoreCase(normalizado)) {
                return item;
            }
        }
        throw new BusinessRuleException("Periodicidade inválida: " + valor);
    }

    private ServicoResponseDTO toResponseDTO(ServicoChecklist servico) {
        return ServicoResponseDTO.builder()
                .id(servico.getId())
                .nomeServico(servico.getNomeServico())
                .categoriaAplicavel(servico.getCategoriaAplicavel())
                .periodicidadePadrao(servico.getPeriodicidadePadrao() != null ? servico.getPeriodicidadePadrao().name() : null)
                .nivelCriticidade(servico.getNivelCriticidade())
                .status(Boolean.TRUE.equals(servico.getStatus()) ? "Ativo" : "Inativo")
                .orientacoesTecnicas(servico.getOrientacoesTecnicas())
                .ordem(servico.getOrdem())
                .criadoEm(servico.getCriadoEm())
                .build();
    }
}