package br.com.medtechprev.api.models.enums;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PerfilUsuarioEnum {

    OPERADOR("Auxiliar de Suporte TI"),
    ANALISTA("Analista de TI"),
    TECNICO_CAMPO("Técnico de Campo"),
    GESTOR("Administrador Geral de TI (Master)");

    private final String descricao;

    public static PerfilUsuarioEnum fromString(String valor) {
        if (valor == null || valor.isBlank()) return OPERADOR;
        for (PerfilUsuarioEnum perfil : values()) {
            if (perfil.name().equalsIgnoreCase(valor.trim())
                    || perfil.getDescricao().equalsIgnoreCase(valor.trim())) {
                return perfil;
            }
        }
        return OPERADOR;
    }
}
