package br.com.medtechprev.api.models;

import br.com.medtechprev.api.models.enums.PeriodicidadeEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_servicos_checklist")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class ServicoChecklist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome_servico", nullable = false, length = 200)
    private String nomeServico;

    @Column(name = "categoria_aplicavel", length = 50)
    private String categoriaAplicavel;

    @Enumerated(EnumType.STRING)
    @Column(name = "periodicidade_padrao", length = 20)
    private PeriodicidadeEnum periodicidadePadrao;

    @Column(name = "nivel_criticidade", length = 20)
    private String nivelCriticidade;

    @Column(name = "orientacoes_tecnicas", columnDefinition = "TEXT")
    private String orientacoesTecnicas;

    @Column(name = "ordem")
    private Integer ordem;

    @Builder.Default
    @Column(nullable = false)
    private Boolean status = true;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    public void prePersist() {
        if (this.criadoEm == null) {
            this.criadoEm = LocalDateTime.now();
        }
    }
}