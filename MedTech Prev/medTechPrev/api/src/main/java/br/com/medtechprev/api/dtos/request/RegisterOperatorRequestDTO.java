package br.com.medtechprev.api.dtos.request;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterOperatorRequestDTO {

    @NotBlank(message = "O nome completo é obrigatório.")
    private String nome;

    @NotBlank(message = "A matrícula ou crachá é obrigatório.")
    private String matricula;

    @NotBlank(message = "O cargo/função é obrigatório.")
    private String cargo;

    @NotBlank(message = "O setor de alocação é obrigatório.")
    private String setor;

    @NotBlank(message = "O e-mail corporativo é obrigatório.")
    @Email(message = "Informe um endereço de e-mail válido.")
    private String email;

    @NotBlank(message = "A senha é obrigatória.")
    private String senha;

    @NotBlank(message = "A confirmação de senha é obrigatória.")
    private String confirmarSenha;

    @NotNull(message = "O aceite dos termos de segurança é obrigatório.")
    @AssertTrue(message = "Você precisa aceitar os termos de segurança para se cadastrar.")
    private Boolean termosAceitos;
}
