package br.com.medtechprev.api.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioUpdateDTO {

    @NotBlank(message = "O nome completo é obrigatório.")
    private String nomeCompleto;

    private String cargo;

    @NotBlank(message = "O setor de alocação é obrigatório.")
    private String setorAlocacao;

    @NotBlank(message = "O e-mail corporativo é obrigatório.")
    @Email(message = "Informe um endereço de e-mail válido.")
    private String email;

    private String novaSenha;
}


