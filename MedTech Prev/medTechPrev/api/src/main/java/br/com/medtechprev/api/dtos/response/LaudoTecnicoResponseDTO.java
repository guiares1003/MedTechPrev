package br.com.medtechprev.api.dtos.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LaudoTecnicoResponseDTO {

    private String patrimonio;
    private String modeloEquipamento;
    private String numeroSerie;
    private String setorHospitalar;
    private String descricaoAlocacao;
    private LocalDateTime dataExecucao;
    private String tecnicoResponsavel;
    private String statusSemestral;
    private String parecerGeral;
    private String hashSha256;
    private List<ItemLaudoResponseDTO> itensChecklist;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemLaudoResponseDTO {
        private String nomeServico;
        private String executado;
        private String periodo;
        private String situacao;
        private String observacao;
    }
}
