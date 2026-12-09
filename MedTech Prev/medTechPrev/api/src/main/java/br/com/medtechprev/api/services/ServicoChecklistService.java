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
import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicoChecklistService {

    private final ServicoChecklistRepository servicoChecklistRepository;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public List<ServicoResponseDTO> listarTodosServicos() {
        return servicoChecklistRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ServicoResponseDTO> listarServicosAtivos() {
        return servicoChecklistRepository.findByStatusTrue()
                .stream()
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

        ServicoChecklist servico = ServicoChecklist.builder()
                .nomeServico(dto.getNomeServico())
                .categoriaAplicavel(dto.getCategoriaAplicavel())
                .periodicidadePadrao(parsePeriodicidade(dto.getPeriodicidadePadrao()))
                .nivelCriticidade(dto.getNivelCriticidade())
                .orientacoesTecnicas(dto.getOrientacoesTecnicas())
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
                .criadoEm(servico.getCriadoEm())
                .build();
    }
}