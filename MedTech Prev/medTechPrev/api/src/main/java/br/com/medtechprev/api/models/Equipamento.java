package br.com.medtechprev.api.models;

import br.com.medtechprev.api.models.enums.CategoriaEquipamentoEnum;
import br.com.medtechprev.api.models.enums.PeriodicidadeEnum;
import br.com.medtechprev.api.models.enums.StatusPReventivaEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_equipamentos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Equipamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String patrimonio;

    @Column(name = "numero_serie", unique = true, length = 100)
    private String numeroSerie;

    @Column(nullable = false, length = 150)
    private String modelo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private CategoriaEquipamentoEnum categoria;

    @Column(length = 100)
    private String fabricante;

    @Column(name = "setor_hospitalar", nullable = false, length = 100)
    private String setorHospitalar;

    @Column(name = "ip_hostname", length = 100)
    private String ipHostname;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PeriodicidadeEnum periodicidade;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_preventiva", length = 30)
    private StatusPReventivaEnum statusPreventiva;

    @Builder.Default
    @Column(name = "status_ativo", nullable = false)
    private Boolean statusAtivo = true;

    @Column(name = "descricao_alocacao", columnDefinition = "TEXT")
    private String descricaoAlocacao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    public void prePersist() {
        if (this.criadoEm == null) {
            this.criadoEm = LocalDateTime.now();
        }
        if (this.statusPreventiva == null) {
            this.statusPreventiva = StatusPReventivaEnum.PENDENTE;
        }
    }
}
