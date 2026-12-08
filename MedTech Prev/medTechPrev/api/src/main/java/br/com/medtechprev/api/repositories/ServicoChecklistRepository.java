package br.com.medtechprev.api.repositories;
import br.com.medtechprev.api.models.ServicoChecklist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServicoChecklistRepository extends JpaRepository<ServicoChecklist, Long> {

    List<ServicoChecklist> findByStatusTrue();

    List<ServicoChecklist> findByCategoriaAplicavel(String categoriaAplicavel);

    List<ServicoChecklist> findByStatusTrueAndCategoriaAplicavelIn(List<String> categorias);
}
