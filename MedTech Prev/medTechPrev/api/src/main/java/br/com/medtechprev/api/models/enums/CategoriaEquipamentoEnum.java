package br.com.medtechprev.api.models.enums;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CategoriaEquipamentoEnum {
    IMPRESSORA("impressora", "Impressora Laser"), DESKTOP("desktop", "Desktop / Wrokstation"),
    SERVIDOR("servidor", "Servidor / Switch"), OUTRO("outro", "Coletor / Periférico");

    private final String codigo;
    private final String descricao;

    public static CategoriaEquipamentoEnum fromCodigo(String codigo){
        for(CategoriaEquipamentoEnum cat : values()) {
            if (cat.getCodigo().equalsIgnoreCase(codigo)){
                return cat;
            }

        }
        return OUTRO;
    }

}
