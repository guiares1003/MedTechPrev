package br.com.medtechprev.api.dtos.request;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ManutencaoExecutionRequestDTO {

    @NotBlank(message = "O patrimônio do equipamento é obrigatório.")
    private String patrimonio;

    @NotNull(message = "O ID do técnico responsável é obrigatório.")
    private Long usuarioId;

    private String parecerGeral;

    @NotEmpty(message = "O checklist deve conter ao menos um item avaliado.")
    @Valid
    private List<ItemManutencaoExecutionRequestDTO> itens;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemManutencaoExecutionRequestDTO {

        @NotBlank(message = "O nome do serviço é obrigatório.")
        private String nomeServico;

        @NotBlank(message = "O status de execução (Feito/Não feito) é obrigatório.")
        private String executado;

        @NotBlank(message = "O período aplicado é obrigatório.")
        private String periodo;

        @NotBlank(message = "A situação (Ok/Não Ok) é obrigatória.")
        private String situacao;

        private String observacao;
    }
}
