package br.com.medtechprev.api.models.enums;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PeriodicidadeEnum {

    MENSAL("Mensal"),
    SEMESTRAL("Semestral"),
    ANUAL("Anual");

    private final String descricao;

    public static PeriodicidadeEnum fromDescricao(String valor) {
        if (valor == null || valor.isBlank()) return SEMESTRAL;
        for (PeriodicidadeEnum p : values()) {
            if (p.name().equalsIgnoreCase(valor.trim())
                    || p.getDescricao().equalsIgnoreCase(valor.trim())) {
                return p;
            }
        }
        return SEMESTRAL;
    }
}
