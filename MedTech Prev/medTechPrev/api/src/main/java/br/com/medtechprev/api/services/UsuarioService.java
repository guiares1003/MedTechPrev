package br.com.medtechprev.api.services;

import br.com.medtechprev.api.exceptions.BusinessRuleException;
import br.com.medtechprev.api.exceptions.ResourceNotFoundException;
import br.com.medtechprev.api.models.Usuario;
import br.com.medtechprev.api.repositories.UsuarioRepoistory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepoistory usuarioRepository;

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

    /**
     * Valida as 5 regras rígidas de segurança de senha hospitalares:
     * 1. Mínimo 6 caracteres
     * 2. Pelo menos 1 letra Maiúscula e 1 Minúscula
     * 3. Pelo menos 1 caractere especial (!@#$%^&*...)
     * 4. Sem partes do nome completo do usuário
     * 5. Sem sequências numéricas ou alfabéticas (123, abc, qwerty)
     */
    public void validarRegrasSenha(String senha, String nomeCompleto) {
        if (senha == null || senha.length() < 6) {
            throw new BusinessRuleException("A senha deve possuir no mínimo 6 caracteres.");
        }

        boolean hasUpper = senha.matches(".*[A-Z].*");
        boolean hasLower = senha.matches(".*[a-z].*");
        boolean hasSpecial = senha.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");

        if (!hasUpper) {
            throw new BusinessRuleException("A senha deve conter ao menos 1 letra maiúscula.");
        }
        if (!hasLower) {
            throw new BusinessRuleException("A senha deve conter ao menos 1 letra minúscula.");
        }
        if (!hasSpecial) {
            throw new BusinessRuleException("A senha deve conter ao menos 1 caractere especial (!, @, #, $, %, &...).");
        }

        // Regra: Sem partes do nome
        if (nomeCompleto != null && !nomeCompleto.isBlank()) {
            List<String> partesNome = Arrays.stream(nomeCompleto.toLowerCase().split("\\s+"))
                    .filter(p -> p.length() >= 3)
                    .toList();

            String senhaLower = senha.toLowerCase();
            for (String parte : partesNome) {
                if (senhaLower.contains(parte)) {
                    throw new BusinessRuleException("A senha não pode conter partes do seu nome ('" + parte + "').");
                }
            }
        }

        // Regra: Sem sequências óbvias
        String lowerSenha = senha.toLowerCase();
        String[] sequenciasProibidas = {"123", "321", "abc", "cba", "qwerty", "asdf"};
        for (String seq : sequenciasProibidas) {
            if (lowerSenha.contains(seq)) {
                throw new BusinessRuleException("A senha não pode conter sequências óbvias (" + seq + ").");
            }
        }
    }
}
