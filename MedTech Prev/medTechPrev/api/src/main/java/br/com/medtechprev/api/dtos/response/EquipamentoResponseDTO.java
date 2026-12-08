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
public class EquipamentoResponseDTO {
    private Long id;
    private String patrimonio;
    private String numeroSerie;
    private String modelo;
    private String categoria;
    private String fabricante;
    private String setorHospitalar;
    private String ipHostname;
    private String periodicidade;
    private String statusPreventiva;
    private Boolean statusAtivo;
    private String descricaoAlocacao;
    private LocalDateTime dataUltimaPreventiva;
    private String tecnicoUltimaPreventiva;

}
