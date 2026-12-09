package br.com.medtechprev.api.models.enums;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SituacaoServicoEnum {

    OK("Ok"),
    NAO_OK("Não Ok");

    private final String descricao;

    public static SituacaoServicoEnum fromDescricao(String valor) {
        if (valor == null) return NAO_OK;
        String normalizado = valor.trim().toLowerCase();
        if (normalizado.equals("ok")) {
            return OK;
        }
        return NAO_OK;
    }
}

