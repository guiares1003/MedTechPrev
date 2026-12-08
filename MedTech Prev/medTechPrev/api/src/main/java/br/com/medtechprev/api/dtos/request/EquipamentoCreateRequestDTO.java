package br.com.medtechprev.api.dtos.request;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EquipamentoCreateRequestDTO {
    @NotBlank(message = "O número de patrimônio/tag é obrigatório.")
    private String patrimonio;

    @NotBlank(message = "O número de série é obrigatório.")
    private String numeroSerie;

    @NotBlank(message = "O modelo do equipamento é obrigatório.")
    private String modelo;

    @NotBlank(message = "A categoria é obrigatória (ex: impressora, desktop).")
    private String categoria;

    @NotBlank(message = "O fabricante/marca é obrigatório.")
    private String fabricante;

    @NotBlank(message = "O setor hospitalar de alocação é obrigatório.")
    private String setorHospitalar;

    private String ipHostname;

    @NotBlank(message = "A periodicidade de manutenção é obrigatória.")
    private String periodicidade;

    private String descricaoAlocacao;
}
