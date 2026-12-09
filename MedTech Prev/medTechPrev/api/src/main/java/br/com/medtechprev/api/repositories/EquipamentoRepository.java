package br.com.medtechprev.api.repositories;
import br.com.medtechprev.api.models.Equipamento;
import br.com.medtechprev.api.models.enums.CategoriaEquipamentoEnum;
import br.com.medtechprev.api.models.enums.StatusPReventivaEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {

    Optional<Equipamento> findByPatrimonio(String patrimonio);

    Optional<Equipamento> findByNumeroSerie(String numeroSerie);

    List<Equipamento> findByCategoria(CategoriaEquipamentoEnum categoria);

    List<Equipamento> findByStatusPreventiva(StatusPReventivaEnum statusPreventiva);

    List<Equipamento> findBySetorHospitalarContainingIgnoreCase(String setor);

    long countByStatusAtivoTrue();

    long countByStatusPreventiva(StatusPReventivaEnum statusPreventiva);

    long countByCategoria(CategoriaEquipamentoEnum categoria);
}
