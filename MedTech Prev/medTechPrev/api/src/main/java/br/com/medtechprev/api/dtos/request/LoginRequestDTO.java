package br.com.medtechprev.api.dtos.request;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDTO {

    @NotBlank(message = "O e-mail ou matrícula é obrigatório.")
    private String emailOuMatricula;

    @NotBlank(message = "A senha de acesso é obrigatória.")
    private String senha;
}
