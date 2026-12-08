package br.com.medtechprev.api.models.enums;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PeriodicidadeEnum {
    MENSAL("Mensal"), SEMESTRAL("Semestral"), ANUAL("Anual");

    private final String descricao;
}
