package br.com.medtechprev.api.dtos.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServicoCreateRequestDTO {

    @NotBlank(message = "O nome/descrição do serviço é obrigatório.")
    private String nomeServico;

    @NotBlank(message = "A categoria aplicável é obrigatória (ex: Desktops, Impressoras HP, Todos).")
    private String categoriaAplicavel;

    @NotBlank(message = "A periodicidade padrão é obrigatória.")
    private String periodicidadePadrao;

    @NotBlank(message = "O nível de criticidade é obrigatório.")
    private String nivelCriticidade;

    @NotBlank(message = "O status inicial (Ativo/Inativo) é obrigatório.")
    private String status;

    private String orientacoesTecnicas;

    private Integer ordem;
}
