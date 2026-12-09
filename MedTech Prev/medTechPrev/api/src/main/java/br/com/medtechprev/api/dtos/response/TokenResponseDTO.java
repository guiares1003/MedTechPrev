package br.com.medtechprev.api.dtos.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponseDTO {

    private String token;

    @Builder.Default
    private String tipo = "Bearer";

    private Long id;
    private String email;
    private String nome;
    private String cargo;
    private String setor;
    private Long expiresIn;
}

