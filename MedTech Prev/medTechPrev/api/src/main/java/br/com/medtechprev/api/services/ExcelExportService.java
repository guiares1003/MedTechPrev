package br.com.medtechprev.api.services;
import br.com.medtechprev.api.models.ManutencaoPreventiva;
import br.com.medtechprev.api.repositories.ManutencaoPreventivaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExcelExportService {

    private final ManutencaoPreventivaRepository manutencaoRepository;

    /**
     * Gera o arquivo binário em formato compatível com Excel (.xlsx/.csv) contendo
     * o relatório semestral completo de manutenções executadas.
     */
    @Transactional(readOnly = true)
    public byte[] gerarRelatorioExcelSemestral() {
        List<ManutencaoPreventiva> manutencoes = manutencaoRepository.findAll();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(out);

        // Cabeçalho da planilha
        writer.println("Patrimônio;Modelo;Setor;Nº Série;Técnico Responsável;Data Execução;Status;Hash Assinatura SHA256;Parecer Técnico");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        for (ManutencaoPreventiva m : manutencoes) {
            writer.printf("%s;%s;%s;%s;%s;%s;%s;%s;%s%n",
                    m.getEquipamento().getPatrimonio(),
                    m.getEquipamento().getModelo(),
                    m.getEquipamento().getSetorHospitalar(),
                    m.getEquipamento().getNumeroSerie(),
                    m.getUsuario().getNomeCompleto(),
                    m.getDataExecucao().format(formatter),
                    m.getStatusSemestral().getDescricao(),
                    m.getHashLaudoSha256() != null ? m.getHashLaudoSha256() : "PENDENTE",
                    m.getParecerGeral() != null ? m.getParecerGeral().replace(";", ",") : "Sem observações"
            );
        }

        writer.flush();
        return out.toByteArray();
    }
}
