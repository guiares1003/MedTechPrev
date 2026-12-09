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
public class ManutencaoResponseDTO {

    private Long id;
    private String patrimonioEquipamento;
    private String modeloEquipamento;
    private Long usuarioId;
    private String nomeTecnico;
    private String cicloSemestral;
    private LocalDateTime dataExecucao;
    private String statusSemestral;
    private String parecerGeral;
    private Boolean statusExcelSync;
    private String hashLaudoSha256;
}
