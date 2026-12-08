package br.com.medtechprev.api.utils;

import br.com.medtechprev.api.exceptions.BusinessRuleException;

import java.util.Arrays;
import java.util.List;

public class PasswordValidatorUtil {

    private PasswordValidatorUtil() {
        // Construtor privado para classe utilitária estática
    }

    /**
     * Valida as 5 regras rígidas de segurança de senha hospitalares:
     * 1. Mínimo 6 caracteres
     * 2. Pelo menos 1 letra Maiúscula e 1 Minúscula
     * 3. Pelo menos 1 caractere especial (!@#$%^&*...)
     * 4. Sem partes do nome completo do usuário
     * 5. Sem sequências numéricas ou alfabéticas (123, abc, qwerty)
     */
    public static void validarRegrasSenha(String senha, String nomeCompleto) {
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

        // Regra 4: Sem partes do nome completo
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

        // Regra 5: Sem sequências numéricas ou alfabéticas consecutivas
        String lowerSenha = senha.toLowerCase();
        for (int i = 0; i < lowerSenha.length() - 2; i++) {
            char c1 = lowerSenha.charAt(i);
            char c2 = lowerSenha.charAt(i + 1);
            char c3 = lowerSenha.charAt(i + 2);

            if ((c2 == c1 + 1 && c3 == c2 + 1) || (c2 == c1 - 1 && c3 == c2 - 1)) {
                throw new BusinessRuleException("A senha não pode conter sequências numéricas ou alfabéticas seguidas.");
            }
        }

        String[] sequenciasProibidas = {"123", "321", "abc", "cba", "qwerty", "asdf", "zxcv"};
        for (String seq : sequenciasProibidas) {
            if (lowerSenha.contains(seq)) {
                throw new BusinessRuleException("A senha não pode conter sequências óbvias (" + seq + ").");
            }
        }
    }
}

