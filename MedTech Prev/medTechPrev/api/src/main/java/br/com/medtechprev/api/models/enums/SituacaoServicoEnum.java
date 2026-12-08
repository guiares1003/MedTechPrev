package br.com.medtechprev.api.models.enums;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SituacaoServicoEnum {
    OK("Ok"),
    NAO_OK("Nao Ok");

    private final String descricao;
}
