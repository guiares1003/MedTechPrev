package br.com.medtechprev.api.config;

import br.com.medtechprev.api.models.Equipamento;
import br.com.medtechprev.api.models.ServicoChecklist;
import br.com.medtechprev.api.models.Usuario;
import br.com.medtechprev.api.models.enums.CategoriaEquipamentoEnum;
import br.com.medtechprev.api.models.enums.PerfilUsuarioEnum;
import br.com.medtechprev.api.models.enums.PeriodicidadeEnum;
import br.com.medtechprev.api.models.enums.StatusPReventivaEnum;
import br.com.medtechprev.api.repositories.EquipamentoRepository;
import br.com.medtechprev.api.repositories.ServicoChecklistRepository;
import br.com.medtechprev.api.repositories.UsuarioRepoistory;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepoistory usuarioRepository;
    private final ServicoChecklistRepository servicoRepository;
    private final EquipamentoRepository equipamentoRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            Usuario admin = Usuario.builder()
                    .nomeCompleto("Guilherme Ares")
                    .matricula("MAT-2026-001")
                    .cargo(PerfilUsuarioEnum.GESTOR)
                    .setorAlocacao("TI Central / Infraestrutura")
                    .email("guilherme.ares@hospital.com")
                    .senhaHash(passwordEncoder.encode("Admin@2026!"))
                    .status(true)
                    .build();
            usuarioRepository.save(admin);
        }

        if (servicoRepository.count() == 0) {
            servicoRepository.saveAll(List.of(
                    ServicoChecklist.builder()
                            .nomeServico("Limpar cabos internos")
                            .categoriaAplicavel("Desktops")
                            .periodicidadePadrao(PeriodicidadeEnum.SEMESTRAL)
                            .nivelCriticidade("Média")
                            .orientacoesTecnicas("Organizar fiação de fonte e SATA")
                            .status(true)
                            .build(),
                    ServicoChecklist.builder()
                            .nomeServico("Abrir computador e limpar poeira")
                            .categoriaAplicavel("Desktops")
                            .periodicidadePadrao(PeriodicidadeEnum.SEMESTRAL)
                            .nivelCriticidade("Alta")
                            .orientacoesTecnicas("Usar soprador térmico e pincel antiestático")
                            .status(true)
                            .build(),
                    ServicoChecklist.builder()
                            .nomeServico("Teste de Impressão / Diagnóstico Hardware")
                            .categoriaAplicavel("Impressoras HP")
                            .periodicidadePadrao(PeriodicidadeEnum.MENSAL)
                            .nivelCriticidade("Média")
                            .orientacoesTecnicas("Imprimir folha de alinhamento e qualidade")
                            .status(true)
                            .build(),
                    ServicoChecklist.builder()
                            .nomeServico("Validação da fila no sistema hospitalar Tasy / MI4U")
                            .categoriaAplicavel("Todos")
                            .periodicidadePadrao(PeriodicidadeEnum.SEMESTRAL)
                            .nivelCriticidade("Alta")
                            .orientacoesTecnicas("Testar envio de spooler de impressão de teste")
                            .status(true)
                            .build()
            ));
        }

        if (equipamentoRepository.count() == 0) {
            equipamentoRepository.saveAll(List.of(
                    Equipamento.builder()
                            .patrimonio("004829")
                            .numeroSerie("BRH8J1920X")
                            .modelo("HP Color LaserJet MFP 4303")
                            .categoria(CategoriaEquipamentoEnum.IMPRESSORA)
                            .fabricante("HP")
                            .setorHospitalar("Bloco B - Recepção")
                            .ipHostname("192.168.1.104")
                            .periodicidade(PeriodicidadeEnum.SEMESTRAL)
                            .statusPreventiva(StatusPReventivaEnum.PENDENTE)
                            .statusAtivo(true)
                            .descricaoAlocacao("Impressora multifuncional de alto fluxo na Recepção Principal.")
                            .build(),
                    Equipamento.builder()
                            .patrimonio("005112")
                            .numeroSerie("DL7090-UTI-88")
                            .modelo("Desktop Dell OptiPlex 7090")
                            .categoria(CategoriaEquipamentoEnum.DESKTOP)
                            .fabricante("Dell")
                            .setorHospitalar("UTI Adulto")
                            .ipHostname("192.168.2.45")
                            .periodicidade(PeriodicidadeEnum.SEMESTRAL)
                            .statusPreventiva(StatusPReventivaEnum.PENDENTE)
                            .statusAtivo(true)
                            .descricaoAlocacao("Estação de Enfermagem UTI Adulto - Leito 04.")
                            .build()
            ));
        }
    }
}