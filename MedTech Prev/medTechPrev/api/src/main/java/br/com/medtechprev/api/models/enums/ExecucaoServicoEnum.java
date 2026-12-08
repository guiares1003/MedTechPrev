package br.com.medtechprev.api.models.enums;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExecucaoServicoEnum {
    FEITO("Feito"), NAO_FEITO("Não feito");

    private final String descricao;
}
