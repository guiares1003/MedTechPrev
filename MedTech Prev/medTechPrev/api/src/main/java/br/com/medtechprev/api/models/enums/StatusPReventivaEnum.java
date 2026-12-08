package br.com.medtechprev.api.models.enums;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StatusPReventivaEnum {
    CONCLUIDO("concluido", "Concluida"),
    PENDENTE("pendente", "Pendente"),
    ATRASADO("atrasado", "Atrasado");

    private final String codigo;
    private final String descricao;

    public static StatusPReventivaEnum fromCodigo(String codigo){
        for (StatusPReventivaEnum status : values()){
            if (status.getCodigo().equalsIgnoreCase(codigo)){
                return status;
            }
        }
        return PENDENTE;
    }

}
