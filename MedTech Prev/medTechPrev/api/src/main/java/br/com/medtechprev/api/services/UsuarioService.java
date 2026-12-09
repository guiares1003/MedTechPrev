package br.com.medtechprev.api.services;

import br.com.medtechprev.api.dtos.request.UsuarioUpdateDTO;
import br.com.medtechprev.api.dtos.response.UsuarioResponseDTO;
import br.com.medtechprev.api.exceptions.BusinessRuleException;
import br.com.medtechprev.api.exceptions.ResourceNotFoundException;
import br.com.medtechprev.api.models.Usuario;
import br.com.medtechprev.api.models.enums.PerfilUsuarioEnum;
import br.com.medtechprev.api.repositories.UsuarioRepoistory;
import br.com.medtechprev.api.utils.PasswordValidatorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepoistory usuarioRepository;
    private final AuditLogService auditLogService;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarDtoPorId(Long id) {
        return mapToResponseDTO(buscarPorId(id));
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário/Técnico não encontrado para o ID: " + id));
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado para o e-mail: " + email));
    }

    @Transactional
    public UsuarioResponseDTO atualizarUsuario(Long id, UsuarioUpdateDTO dto) {
        Usuario usuario = buscarPorId(id);

        if (!usuario.getEmail().equalsIgnoreCase(dto.getEmail()) && usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessRuleException("Já existe outro operador utilizando o e-mail informado.");
        }

        usuario.setNomeCompleto(dto.getNomeCompleto());
        usuario.setSetorAlocacao(dto.getSetorAlocacao());
        usuario.setEmail(dto.getEmail());

        if (dto.getCargo() != null && !dto.getCargo().isBlank()) {
            usuario.setCargo(PerfilUsuarioEnum.fromString(dto.getCargo()));
        }

        if (dto.getNovaSenha() != null && !dto.getNovaSenha().isBlank()) {
            PasswordValidatorUtil.validarRegrasSenha(dto.getNovaSenha(), dto.getNomeCompleto());
            usuario.setSenhaHash(passwordEncoder.encode(dto.getNovaSenha()));
        }

        usuarioRepository.save(usuario);
        auditLogService.registrarLog(usuario, "info", "Perfil Atualizado", "Dados cadastrais de " + usuario.getNomeCompleto() + " atualizados.");

        return mapToResponseDTO(usuario);
    }

    @Transactional
    public void alternarStatus(Long id) {
        Usuario usuario = buscarPorId(id);
        usuario.setStatus(!usuario.getStatus());
        usuarioRepository.save(usuario);

        auditLogService.registrarLog(usuario, "warning", "Status de Operador Alterado",
                "Operador " + usuario.getNomeCompleto() + " agora está " + (usuario.getStatus() ? "Ativo" : "Inativo"));
    }

    public UsuarioResponseDTO mapToResponseDTO(Usuario usuario) {
        return UsuarioResponseDTO.builder()
                .id(usuario.getId())
                .nomeCompleto(usuario.getNomeCompleto())
                .matricula(usuario.getMatricula())
                .cargo(usuario.getCargo() != null ? usuario.getCargo().getDescricao() : "-")
                .setorAlocacao(usuario.getSetorAlocacao())
                .email(usuario.getEmail())
                .status(usuario.getStatus())
                .criadoEm(usuario.getCriadoEm())
                .build();
    }
}
