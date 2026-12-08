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
public class AuditLogResponseDTO {
    private Long id;
    private String horaFormatada;
    private LocalDateTime dataHora;
    private String tituloAcao;
    private String descricao;
    private String tipoEvento;
    private String usuarioEmail;

}
