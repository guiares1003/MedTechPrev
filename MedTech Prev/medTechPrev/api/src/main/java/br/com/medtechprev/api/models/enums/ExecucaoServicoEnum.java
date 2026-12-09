package br.com.medtechprev.api.models.enums;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExecucaoServicoEnum {

    FEITO("Feito"),
    NAO_FEITO("Não feito");

    private final String descricao;

    public static ExecucaoServicoEnum fromDescricao(String valor) {
        if (valor == null) return NAO_FEITO;
        String normalizado = valor.trim().toLowerCase();
        if (normalizado.equals("feito")) {
            return FEITO;
        }
        return NAO_FEITO;
    }
}
