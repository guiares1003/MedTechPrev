package br.com.medtechprev.api.models.enums;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StatusPReventivaEnum {

    CONCLUIDO("concluido", "Concluída"),
    PENDENTE("pendente", "Pendente"),
    ATRASADO("atrasado", "Atrasado");

    private final String codigo;
    private final String descricao;

    public static StatusPReventivaEnum fromCodigo(String valor) {
        if (valor == null) return PENDENTE;
        for (StatusPReventivaEnum status : values()) {
            if (status.getCodigo().equalsIgnoreCase(valor.trim())
                    || status.getDescricao().equalsIgnoreCase(valor.trim())
                    || status.name().equalsIgnoreCase(valor.trim())) {
                return status;
            }
        }
        return PENDENTE;
    }
}
