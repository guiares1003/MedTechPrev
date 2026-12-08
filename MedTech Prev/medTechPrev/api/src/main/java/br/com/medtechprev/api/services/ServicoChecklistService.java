package br.com.medtechprev.api.services;

import br.com.medtechprev.api.dtos.request.ServicoCreateRequestDTO;
import br.com.medtechprev.api.dtos.response.ServicoResponseDTO;
import br.com.medtechprev.api.exceptions.ResourceNotFoundException;
import br.com.medtechprev.api.models.ServicoChecklist;
import br.com.medtechprev.api.models.enums.PeriodicidadeEnum;
import br.com.medtechprev.api.repositories.ServicoChecklistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicoChecklistService {

    private final ServicoChecklistRepository servicoRepository;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public List<ServicoResponseDTO> listarTodosServicos() {
        return servicoRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ServicoResponseDTO> listarServicosAtivos() {
        return servicoRepository.findByStatusTrue()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional
    public ServicoResponseDTO cadastrarServico(ServicoCreateRequestDTO dto) {
        ServicoChecklist servico = ServicoChecklist.builder()
                .nomeServico(dto.getNomeServico())
                .categoriaAplicavel(dto.getCategoriaAplicavel())
                .periodicidadePadrao(PeriodicidadeEnum.valueOf(dto.getPeriodicidadePadrao().toUpperCase()))
                .nivelCriticidade(dto.getNivelCriticidade())
                .orientacoesTecnicas(dto.getOrientacoesTecnicas())
                .status(dto.getStatus().equalsIgnoreCase("Ativo"))
                .build();

        servicoRepository.save(servico);

        auditLogService.registrarLog(null, "info", "Serviço Cadastrado", "Procedimento '" + servico.getNomeServico() + "' adicionado ao catálogo.");

        return mapToResponseDTO(servico);
    }

    @Transactional
    public void alternarStatusServico(Long id) {
        ServicoChecklist s = servicoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Serviço não encontrado no catálogo para o ID: " + id));

        s.setStatus(!s.getStatus());
        servicoRepository.save(s);

        auditLogService.registrarLog(null, "info", "Status de Serviço Alterado", "Serviço '" + s.getNomeServico() + "' alterado para " + (s.getStatus() ? "Ativo" : "Inativo"));
    }

    @Transactional
    public void excluirServico(Long id) {
        ServicoChecklist s = servicoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Serviço não encontrado no catálogo para o ID: " + id));

        servicoRepository.delete(s);
        auditLogService.registrarLog(null, "warning", "Serviço Removido", "Procedimento '" + s.getNomeServico() + "' foi removido do catálogo.");
    }

    private ServicoResponseDTO mapToResponseDTO(ServicoChecklist s) {
        return ServicoResponseDTO.builder()
                .id(s.getId())
                .nomeServico(s.getNomeServico())
                .categoriaAplicavel(s.getCategoriaAplicavel())
                .periodicidadePadrao(s.getPeriodicidadePadrao() != null ? s.getPeriodicidadePadrao().getDescricao() : "Semestral")
                .nivelCriticidade(s.getNivelCriticidade())
                .status(s.getStatus() ? "Ativo" : "Inativo")
                .orientacoesTecnicas(s.getOrientacoesTecnicas())
                .criadoEm(s.getCriadoEm())
                .build();
    }
}

