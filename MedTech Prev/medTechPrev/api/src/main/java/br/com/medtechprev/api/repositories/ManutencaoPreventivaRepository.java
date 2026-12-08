package br.com.medtechprev.api.repositories;
import br.com.medtechprev.api.models.ManutencaoPreventiva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ManutencaoPreventivaRepository extends JpaRepository<ManutencaoPreventiva, Long> {

    Optional<ManutencaoPreventiva> findByHashLaudoSha256(String hashLaudoSha256);

    List<ManutencaoPreventiva> findByEquipamentoPatrimonio(String patrimonio);

    List<ManutencaoPreventiva> findByUsuarioId(Long usuarioId);

    List<ManutencaoPreventiva> findByCicloSemestral(String cicloSemestral);

    Optional<ManutencaoPreventiva> findTopByEquipamentoPatrimonioOrderByDataExecucaoDesc(String patrimonio);
}
