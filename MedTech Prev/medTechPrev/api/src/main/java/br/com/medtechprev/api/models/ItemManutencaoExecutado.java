package br.com.medtechprev.api.models;
import br.com.medtechprev.api.models.enums.ExecucaoServicoEnum;
import br.com.medtechprev.api.models.enums.PeriodicidadeEnum;
import br.com.medtechprev.api.models.enums.SituacaoServicoEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_manutencao_itens")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class ItemManutencaoExecutado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manutencao_id", nullable = false)
    private ManutencaoPreventiva manutencao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "servico_id")
    private ServicoChecklist servico;

    @Column(name = "nome_servico", nullable = false, length = 200)
    private String nomeServico;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExecucaoServicoEnum executado;

    @Enumerated(EnumType.STRING)
    @Column(name = "periodo_aplicado", length = 20)
    private PeriodicidadeEnum periodoAplicado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SituacaoServicoEnum situacao;

    @Column(name = "observacao_item", columnDefinition = "TEXT")
    private String observacaoItem;
}


