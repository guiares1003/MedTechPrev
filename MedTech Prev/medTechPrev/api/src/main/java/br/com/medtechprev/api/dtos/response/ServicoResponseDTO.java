package br.com.medtechprev.api.dtos.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServicoResponseDTO {

    private Long id;
    private String nomeServico;
    private String categoriaAplicavel;
    private String periodicidadePadrao;
    private String nivelCriticidade;
    private String status;
    private String orientacoesTecnicas;
    private LocalDateTime criadoEm;
    private Integer ordem;
}

