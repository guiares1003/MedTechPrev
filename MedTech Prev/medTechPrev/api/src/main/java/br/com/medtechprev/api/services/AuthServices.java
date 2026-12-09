package br.com.medtechprev.api.services;

import br.com.medtechprev.api.dtos.request.LoginRequestDTO;
import br.com.medtechprev.api.dtos.request.RegisterOperatorRequestDTO;
import br.com.medtechprev.api.dtos.response.TokenResponseDTO;
import br.com.medtechprev.api.exceptions.BusinessRuleException;
import br.com.medtechprev.api.exceptions.UnauthorizedException;
import br.com.medtechprev.api.models.Usuario;
import br.com.medtechprev.api.models.enums.PerfilUsuarioEnum;
import br.com.medtechprev.api.repositories.UsuarioRepoistory;
import br.com.medtechprev.api.utils.PasswordValidatorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServices {

    private final UsuarioRepoistory usuarioRepository;
    private final AuditLogService auditLogService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public TokenResponseDTO autenticar(LoginRequestDTO dto) {
        Usuario usuario = usuarioRepository.findByEmailOrMatricula(dto.getEmailOuMatricula(), dto.getEmailOuMatricula())
                .orElseThrow(() -> new UnauthorizedException("Credenciais inválidas. Verifique e-mail/matrícula e senha."));

        if (!usuario.getStatus()) {
            throw new UnauthorizedException("Usuário inativo no sistema hospitalar.");
        }

        if (!passwordEncoder.matches(dto.getSenha(), usuario.getSenhaHash())) {
            throw new UnauthorizedException("Credenciais inválidas. Verifique e-mail/matrícula e senha.");
        }

        auditLogService.registrarLog(usuario, "info", "Turno Iniciado", "Operador autenticado no sistema hospitalar.");

        return TokenResponseDTO.builder()
                .token("jwt_token_medtech_" + UUID.randomUUID())
                .tipo("Bearer")
                .id(usuario.getId())
                .email(usuario.getEmail())
                .nome(usuario.getNomeCompleto())
                .cargo(usuario.getCargo().getDescricao())
                .setor(usuario.getSetorAlocacao())
                .expiresIn(86400L)
                .build();
    }

    @Transactional
    public TokenResponseDTO registrarOperador(RegisterOperatorRequestDTO dto) {
        if (!dto.getSenha().equals(dto.getConfirmarSenha())) {
            throw new BusinessRuleException("A confirmação de senha não confere com a senha digitada.");
        }

        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessRuleException("Já existe um operador cadastrado com o e-mail informado.");
        }

        if (usuarioRepository.existsByMatricula(dto.getMatricula())) {
            throw new BusinessRuleException("Já existe um operador cadastrado com a matrícula/crachá informada.");
        }

        PasswordValidatorUtil.validarRegrasSenha(dto.getSenha(), dto.getNome());

        Usuario novoUsuario = Usuario.builder()
                .nomeCompleto(dto.getNome())
                .matricula(dto.getMatricula())
                .cargo(PerfilUsuarioEnum.fromString(dto.getCargo()))
                .setorAlocacao(dto.getSetor())
                .email(dto.getEmail())
                .senhaHash(passwordEncoder.encode(dto.getSenha()))
                .status(true)
                .build();

        usuarioRepository.save(novoUsuario);

        auditLogService.registrarLog(novoUsuario, "success", "Novo Operador Registrado",
                "Cadastro do técnico " + novoUsuario.getNomeCompleto() + " concluído com sucesso.");

        return TokenResponseDTO.builder()
                .token("jwt_token_medtech_" + UUID.randomUUID())
                .tipo("Bearer")
                .id(novoUsuario.getId())
                .email(novoUsuario.getEmail())
                .nome(novoUsuario.getNomeCompleto())
                .cargo(novoUsuario.getCargo().getDescricao())
                .setor(novoUsuario.getSetorAlocacao())
                .expiresIn(86400L)
                .build();
    }
}
