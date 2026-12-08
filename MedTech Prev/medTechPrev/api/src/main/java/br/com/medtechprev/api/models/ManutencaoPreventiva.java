package br.com.medtechprev.api.models;
import br.com.medtechprev.api.models.enums.StatusPReventivaEnum;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tb_manutencoes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class ManutencaoPreventiva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipamento_id", nullable = false)
    private Equipamento equipamento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "ciclo_semestral", nullable = false, length = 10)
    private String cicloSemestral;

    @Column(name = "data_execucao", nullable = false)
    private LocalDateTime dataExecucao;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_semestral", length = 30)
    private StatusPReventivaEnum statusSemestral;

    @Column(name = "parecer_geral", columnDefinition = "TEXT")
    private String parecerGeral;

    @Builder.Default
    @Column(name = "status_excel_sync", nullable = false)
    private Boolean statusExcelSync = false;

    @Column(name = "hash_laudo_sha256", unique = true, length = 64)
    private String hashLaudoSha256;

    @Builder.Default
    @OneToMany(mappedBy = "manutencao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemManutencaoExecutado> itens = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (this.dataExecucao == null) {
            this.dataExecucao = LocalDateTime.now();
        }
    }
}
