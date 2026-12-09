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
public class UsuarioResponseDTO {

    private Long id;
    private String nomeCompleto;
    private String matricula;
    private String cargo;
    private String setorAlocacao;
    private String email;
    private Boolean status;
    private LocalDateTime criadoEm;
}
