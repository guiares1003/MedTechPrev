package br.com.medtechprev.api.models.enums;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CategoriaEquipamentoEnum {

    IMPRESSORA("impressora", "Impressora Laser"),
    DESKTOP("desktop", "Desktop / Workstation"),
    SERVIDOR("servidor", "Servidor / Switch"),
    OUTRO("outro", "Coletor / Periférico");

    private final String codigo;
    private final String descricao;

    public static CategoriaEquipamentoEnum fromCodigo(String valor) {
        if (valor == null) return OUTRO;
        for (CategoriaEquipamentoEnum cat : values()) {
            if (cat.getCodigo().equalsIgnoreCase(valor.trim())
                    || cat.getDescricao().equalsIgnoreCase(valor.trim())
                    || cat.name().equalsIgnoreCase(valor.trim())) {
                return cat;
            }
        }
        return OUTRO;
    }
}

