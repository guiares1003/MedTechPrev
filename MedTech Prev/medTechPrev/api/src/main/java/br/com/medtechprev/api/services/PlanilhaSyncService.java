package br.com.medtechprev.api.services;

import br.com.medtechprev.api.models.Equipamento;
import br.com.medtechprev.api.models.enums.CategoriaEquipamentoEnum;
import br.com.medtechprev.api.models.enums.PeriodicidadeEnum;
import br.com.medtechprev.api.models.enums.StatusPReventivaEnum;
import br.com.medtechprev.api.repositories.EquipamentoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlanilhaSyncService {

    private final EquipamentoRepository equipamentoRepository;

    @Value("${medtechprev.planilha.caminho}")
    private String caminhoPlanilha;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Pattern PADRAO_SUFIXO_LINHA = Pattern.compile("^(.*?)-L(\\d+)$");
    private final DataFormatter dataFormatter = new DataFormatter();

    private volatile long ultimaModificacaoConhecida = -1L;
    private final Map<String, LocalDate> filaPreventivasPendentes = new ConcurrentHashMap<>();
    private final Map<String, Equipamento> filaNovosEquipamentosPendentes = new ConcurrentHashMap<>();
    private final Set<String> filaRemocoesPendentes = ConcurrentHashMap.newKeySet();

    private static class ColunaSemestre {
        final String nome;
        final int indice;

        ColunaSemestre(String nome, int indice) {
            this.nome = nome;
            this.indice = indice;
        }
    }

    // ==================== 1. CARGA INICIAL AO SUBIR O BACKEND ====================

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void sincronizarNaInicializacao() {
        File arquivo = new File(caminhoPlanilha);
        if (!arquivo.exists()) {
            log.warn("Planilha não encontrada em: {}", caminhoPlanilha);
            return;
        }
        importarPlanilhaParaBanco(arquivo);
    }

    // ==================== 2. MONITORAMENTO CONTÍNUO (PLANILHA <-> SITE) ====================

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public synchronized void cicloSincronizacao() {
        File arquivo = new File(caminhoPlanilha);
        if (!arquivo.exists()) {
            return;
        }

        if (!filaPreventivasPendentes.isEmpty()
                || !filaNovosEquipamentosPendentes.isEmpty()
                || !filaRemocoesPendentes.isEmpty()) {
            descarregarFilasNaPlanilha(arquivo);
        }

        long modAtual = arquivo.lastModified();
        if (modAtual != ultimaModificacaoConhecida) {
            importarPlanilhaParaBanco(arquivo);
        }
    }

    // ==================== 3. VALIDAÇÃO DE BLOQUEIO & SITE -> PLANILHA ====================

    public void verificarPlanilhaDisponivelParaEscrita() {
        File arquivo = new File(caminhoPlanilha);
        if (!arquivo.exists()) {
            return;
        }

        try (FileChannel channel = FileChannel.open(arquivo.toPath(), StandardOpenOption.WRITE)) {
            // Testa permissão de escrita no Windows sem alterar o arquivo
        } catch (IOException e) {
            throw new PlanilhaBloqueadaException(
                    "Feche a planilha antes de salvar! O arquivo '" + arquivo.getName() + "' está aberto no Excel."
            );
        }
    }

    public synchronized void registrarPreventivaNaPlanilha(String patrimonio, LocalDate dataExecucao) {
        if (patrimonio == null || patrimonio.isBlank()) return;
        verificarPlanilhaDisponivelParaEscrita();

        String patLimpo = limparTexto(patrimonio);
        LocalDate dataFinal = dataExecucao != null ? dataExecucao : LocalDate.now();

        filaRemocoesPendentes.remove(patLimpo);
        filaPreventivasPendentes.put(patLimpo, dataFinal);
        log.info("Fila Planilha -> Preventiva agendada para patrimônio '{}' na data {}.", patLimpo, dataFinal.format(DATE_FMT));

        File arquivo = new File(caminhoPlanilha);
        if (arquivo.exists()) {
            descarregarFilasNaPlanilha(arquivo);
            if (!filaPreventivasPendentes.isEmpty()) {
                throw new PlanilhaBloqueadaException(
                        "Feche a planilha antes de salvar! O arquivo '" + arquivo.getName() + "' está aberto no Excel."
                );
            }
        }
    }

    public synchronized void registrarNovoEquipamentoNaPlanilha(Equipamento equipamento) {
        if (equipamento == null || equipamento.getPatrimonio() == null) return;
        verificarPlanilhaDisponivelParaEscrita();

        String patLimpo = limparTexto(equipamento.getPatrimonio());
        filaRemocoesPendentes.remove(patLimpo);
        filaNovosEquipamentosPendentes.put(patLimpo, equipamento);
        log.info("Fila Planilha -> Novo ativo '{}' agendado para inserção.", patLimpo);

        File arquivo = new File(caminhoPlanilha);
        if (arquivo.exists()) {
            descarregarFilasNaPlanilha(arquivo);
            if (!filaNovosEquipamentosPendentes.isEmpty()) {
                throw new PlanilhaBloqueadaException(
                        "Feche a planilha antes de salvar! O arquivo '" + arquivo.getName() + "' está aberto no Excel."
                );
            }
        }
    }

    public synchronized void removerEquipamentoDaPlanilha(String patrimonio) {
        if (patrimonio == null || patrimonio.isBlank()) return;
        verificarPlanilhaDisponivelParaEscrita();

        String patLimpo = limparTexto(patrimonio);
        filaNovosEquipamentosPendentes.remove(patLimpo);
        filaPreventivasPendentes.remove(patLimpo);
        filaRemocoesPendentes.add(patLimpo);
        log.info("Fila Planilha -> Remoção do ativo '{}' agendada.", patLimpo);

        File arquivo = new File(caminhoPlanilha);
        if (arquivo.exists()) {
            descarregarFilasNaPlanilha(arquivo);
            if (!filaRemocoesPendentes.isEmpty()) {
                throw new PlanilhaBloqueadaException(
                        "Feche a planilha antes de salvar! O arquivo '" + arquivo.getName() + "' está aberto no Excel."
                );
            }
        }
    }

    // ==================== LEITURA: PLANILHA -> POSTGRESQL ====================

    private void importarPlanilhaParaBanco(File arquivo) {
        try (FileInputStream fis = new FileInputStream(arquivo);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = encontrarLinhaCabecalho(sheet);
            if (headerRow == null) {
                log.error("Cabeçalho com 'Patrimônio' não encontrado nas primeiras linhas da planilha.");
                return;
            }

            Map<String, Integer> colunas = mapearColunas(headerRow);
            Integer idxPatrimonio = colunas.get("patrimonio");
            if (idxPatrimonio == null) {
                log.error("Coluna 'Patrimônio' não localizada no cabeçalho da planilha.");
                return;
            }

            Map<String, Equipamento> mapaPorPatrimonio = new HashMap<>();
            Map<String, String> serieParaPatrimonio = new HashMap<>();
            for (Equipamento existente : equipamentoRepository.findAll()) {
                if (existente.getPatrimonio() != null) {
                    String patKey = limparTexto(existente.getPatrimonio()).toLowerCase();
                    mapaPorPatrimonio.put(patKey, existente);
                    if (existente.getNumeroSerie() != null && !existente.getNumeroSerie().isBlank()) {
                        serieParaPatrimonio.put(limparTexto(existente.getNumeroSerie()).toUpperCase(), patKey);
                    }
                }
            }

            int primeiraLinhaDados = headerRow.getRowNum() + 1;
            String semestreAtual = calcularCabecalhoSemestre(LocalDate.now());
            List<ColunaSemestre> colunasSemestrais = listarColunasSemestrais(headerRow);
            Set<String> patrimoniosVistosNaPlanilha = new HashSet<>();

            int importados = 0;
            int ajustadosSemPatOuDuplicados = 0;

            for (int r = primeiraLinhaDados; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String patrimonioBruto = limparTexto(lerTexto(row.getCell(idxPatrimonio)));
                String tipo = limparTexto(lerColuna(row, colunas.get("tipo")));
                String item = limparTexto(lerColuna(row, colunas.get("item")));
                String local = limparTexto(lerColuna(row, colunas.get("local")));
                String numeroSerie = limparTexto(lerColuna(row, colunas.get("ns")));
                String aquisicao = limparTexto(lerColuna(row, colunas.get("aquisicao")));
                String vidaUtil = limparTexto(lerColuna(row, colunas.get("vidaUtil")));

                // Ignora apenas linhas totalmente em branco
                if (patrimonioBruto.isEmpty() && tipo.isEmpty() && item.isEmpty() && local.isEmpty() && numeroSerie.isEmpty()) {
                    continue;
                }

                int linhaExcel = r + 1;
                String patrimonioFinal;
                String patrimonioOriginalInfo = null;

                if (isPatrimonioGenerico(patrimonioBruto)) {
                    patrimonioFinal = "S/P-L" + linhaExcel;
                    if (!patrimonioBruto.isEmpty()) {
                        patrimonioOriginalInfo = patrimonioBruto;
                    }
                    ajustadosSemPatOuDuplicados++;
                } else {
                    String baseKey = patrimonioBruto.toLowerCase();
                    if (patrimoniosVistosNaPlanilha.contains(baseKey)) {
                        patrimonioFinal = patrimonioBruto + "-L" + linhaExcel;
                        patrimonioOriginalInfo = patrimonioBruto + " (duplicado)";
                        ajustadosSemPatOuDuplicados++;
                    } else {
                        patrimonioFinal = patrimonioBruto;
                        patrimoniosVistosNaPlanilha.add(baseKey);
                    }
                }

                if (filaRemocoesPendentes.contains(patrimonioFinal)) continue;

                String ultimaData = null;
                boolean concluidoNoCicloAtual = false;

                for (ColunaSemestre sem : colunasSemestrais) {
                    String valorData = limparTexto(lerTexto(row.getCell(sem.indice)));
                    if (!valorData.isEmpty()) {
                        ultimaData = valorData;
                        if (sem.nome.equalsIgnoreCase(semestreAtual)) {
                            concluidoNoCicloAtual = true;
                        }
                    }
                }

                sincronizarEquipamentoNoBanco(
                        patrimonioFinal,
                        patrimonioOriginalInfo,
                        tipo,
                        item,
                        local,
                        numeroSerie,
                        aquisicao,
                        vidaUtil,
                        ultimaData,
                        concluidoNoCicloAtual,
                        mapaPorPatrimonio,
                        serieParaPatrimonio
                );
                importados++;
            }

            ultimaModificacaoConhecida = arquivo.lastModified();
            log.info("Sincronização Planilha -> PostgreSQL concluída ({} ativos totais | {} sem patrimônio ou com tag repetida).",
                    importados, ajustadosSemPatOuDuplicados);

        } catch (IOException e) {
            log.warn("Arquivo da planilha ocupado no momento da leitura ({}). Tentará novamente em 5s.", e.getMessage());
        }
    }

    // ==================== ESCRITA: POSTGRESQL -> PLANILHA ====================

    private void descarregarFilasNaPlanilha(File arquivo) {
        List<String> remocoesProcessadas = new ArrayList<>();
        List<String> novosProcessados = new ArrayList<>();
        List<String> preventivasProcessadas = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(arquivo);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = encontrarLinhaCabecalho(sheet);
            if (headerRow == null) {
                log.error("Cabeçalho não encontrado ao tentar gravar na planilha.");
                return;
            }

            Map<String, Integer> colunas = mapearColunas(headerRow);
            Integer idxPatrimonio = colunas.get("patrimonio");
            if (idxPatrimonio == null) {
                log.error("Coluna 'Patrimônio' não encontrada ao tentar gravar na planilha.");
                return;
            }

            int primeiraLinhaDados = headerRow.getRowNum() + 1;

            // 1. Prepara remoção de linhas excluídas no site
            if (!filaRemocoesPendentes.isEmpty()) {
                for (String patRemover : new ArrayList<>(filaRemocoesPendentes)) {
                    Row rowAlvo = encontrarLinhaPorPatrimonio(sheet, primeiraLinhaDados, idxPatrimonio, patRemover);
                    if (rowAlvo != null) {
                        int r = rowAlvo.getRowNum();
                        int lastRow = sheet.getLastRowNum();
                        if (r < lastRow) {
                            sheet.shiftRows(r + 1, lastRow, -1);
                        } else {
                            sheet.removeRow(rowAlvo);
                        }
                    }
                    remocoesProcessadas.add(patRemover);
                }
            }

            // 2. Prepara inserção de novos equipamentos cadastrados pelo site
            if (!filaNovosEquipamentosPendentes.isEmpty()) {
                Set<String> patrimoniosExistentes = new HashSet<>();
                for (int r = primeiraLinhaDados; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row != null) {
                        String pat = limparTexto(lerTexto(row.getCell(idxPatrimonio)));
                        if (!pat.isEmpty()) patrimoniosExistentes.add(pat.toLowerCase());
                    }
                }

                for (Map.Entry<String, Equipamento> entry : new ArrayList<>(filaNovosEquipamentosPendentes.entrySet())) {
                    String chave = entry.getKey();
                    Equipamento eq = entry.getValue();
                    String pat = limparTexto(eq.getPatrimonio());

                    if (!patrimoniosExistentes.contains(pat.toLowerCase())) {
                        int novaLinhaIdx = encontrarProximaLinhaLivre(sheet, primeiraLinhaDados, colunas, idxPatrimonio);
                        Row novaLinha = sheet.getRow(novaLinhaIdx);
                        if (novaLinha == null) {
                            novaLinha = sheet.createRow(novaLinhaIdx);
                        }
                        Row linhaModelo = sheet.getRow(Math.max(primeiraLinhaDados, novaLinhaIdx - 1));

                        String tipoPlanilha = converterCategoriaParaPlanilha(eq.getCategoria());
                        String itemPlanilha = (eq.getIpHostname() != null && !eq.getIpHostname().isBlank() && !eq.getIpHostname().startsWith("DHCP"))
                                ? eq.getIpHostname()
                                : eq.getModelo();

                        preencherCelulaComEstilo(novaLinha, linhaModelo, colunas.get("tipo"), tipoPlanilha);
                        preencherCelulaComEstilo(novaLinha, linhaModelo, colunas.get("item"), itemPlanilha);
                        preencherCelulaComEstilo(novaLinha, linhaModelo, colunas.get("local"), eq.getSetorHospitalar());
                        preencherCelulaComEstilo(novaLinha, linhaModelo, idxPatrimonio, pat);
                        preencherCelulaComEstilo(novaLinha, linhaModelo, colunas.get("ns"), eq.getNumeroSerie());
                    }
                    novosProcessados.add(chave);
                }
            }

            // 3. Prepara gravação das datas de preventivas concluídas no site/celular
            if (!filaPreventivasPendentes.isEmpty()) {
                for (Map.Entry<String, LocalDate> entry : new ArrayList<>(filaPreventivasPendentes.entrySet())) {
                    String patAlvo = entry.getKey();
                    LocalDate dataExec = entry.getValue();
                    if (dataExec == null) continue;

                    String cabecalhoSemestre = calcularCabecalhoSemestre(dataExec);
                    int colSemestreIdx = obterOuCriarColunaSemestre(headerRow, cabecalhoSemestre);

                    Row row = encontrarLinhaPorPatrimonio(sheet, primeiraLinhaDados, idxPatrimonio, patAlvo);
                    if (row != null) {
                        Cell cell = row.getCell(colSemestreIdx);
                        if (cell == null) {
                            cell = row.createCell(colSemestreIdx);
                            Row linhaAcima = sheet.getRow(Math.max(primeiraLinhaDados, row.getRowNum() - 1));
                            if (linhaAcima != null && linhaAcima.getCell(colSemestreIdx) != null) {
                                cell.setCellStyle(linhaAcima.getCell(colSemestreIdx).getCellStyle());
                            }
                        }
                        cell.setCellValue(dataExec.format(DATE_FMT));
                        log.info("Célula preparada -> Linha {} | Coluna '{}' (índice {}) | Valor '{}'",
                                row.getRowNum() + 1, cabecalhoSemestre, colSemestreIdx, dataExec.format(DATE_FMT));
                    } else {
                        log.warn("Patrimônio '{}' não encontrado nas linhas da planilha para gravar preventiva.", patAlvo);
                    }
                    preventivasProcessadas.add(patAlvo);
                }
            }

            // Grava fisicamente no arquivo .xlsx
            try (FileOutputStream fos = new FileOutputStream(arquivo)) {
                workbook.write(fos);
                fos.flush();
            }

            // Só limpa as filas após confirmar a gravação no disco
            remocoesProcessadas.forEach(filaRemocoesPendentes::remove);
            novosProcessados.forEach(filaNovosEquipamentosPendentes::remove);
            preventivasProcessadas.forEach(filaPreventivasPendentes::remove);

            ultimaModificacaoConhecida = arquivo.lastModified();
            log.info("Planilha gravada com sucesso em disco! ({} preventiva(s), {} novo(s), {} remoção(ões)).",
                    preventivasProcessadas.size(), novosProcessados.size(), remocoesProcessadas.size());

        } catch (IOException e) {
            log.warn("Planilha aberta no Excel ou bloqueada no Windows: {}. Operação retida.", e.getMessage());
        }
    }

    // ==================== PERSISTÊNCIA NO POSTGRESQL ====================

    private void sincronizarEquipamentoNoBanco(
            String patrimonio,
            String patrimonioOriginalInfo,
            String tipo,
            String item,
            String local,
            String numeroSerie,
            String aquisicao,
            String vidaUtil,
            String ultimaData,
            boolean concluidoNoCicloAtual,
            Map<String, Equipamento> mapaPorPatrimonio,
            Map<String, String> serieParaPatrimonio
    ) {
        String patKey = patrimonio.toLowerCase();
        CategoriaEquipamentoEnum categoria = mapearCategoriaPlanilha(tipo);
        String modeloFinal = !item.isEmpty() ? item : (!tipo.isEmpty() ? tipo : "Ativo #" + patrimonio);
        String setorFinal = !local.isEmpty() ? local : "Não informado";

        String nsLimpo = numeroSerie;
        String observacaoSerieDuplicada = null;

        if (nsLimpo.isEmpty() || nsLimpo.equals("-") || nsLimpo.equalsIgnoreCase("n/a") || nsLimpo.equalsIgnoreCase("s/n")) {
            nsLimpo = null;
        } else {
            String nsKey = nsLimpo.toUpperCase();
            String donoAtualDaSerie = serieParaPatrimonio.get(nsKey);
            if (donoAtualDaSerie != null && !donoAtualDaSerie.equals(patKey)) {
                observacaoSerieDuplicada = nsLimpo;
                nsLimpo = null;
            } else {
                serieParaPatrimonio.put(nsKey, patKey);
            }
        }

        StringBuilder infoAlocacao = new StringBuilder();
        if (!tipo.isEmpty()) infoAlocacao.append("Tipo: ").append(tipo);
        if (patrimonioOriginalInfo != null) infoAlocacao.append(" | Pat. planilha: ").append(patrimonioOriginalInfo);
        if (!aquisicao.isEmpty()) infoAlocacao.append(" | Aquisição: ").append(aquisicao);
        if (!vidaUtil.isEmpty()) infoAlocacao.append(" | Vida útil: ").append(vidaUtil);
        if (observacaoSerieDuplicada != null) {
            infoAlocacao.append(" | N/S planilha: ").append(observacaoSerieDuplicada);
        }
        if (ultimaData != null && !ultimaData.isEmpty()) {
            infoAlocacao.append(" | Última preventiva planilha: ").append(ultimaData);
        }

        Equipamento eq = mapaPorPatrimonio.get(patKey);

        if (eq == null) {
            eq = Equipamento.builder()
                    .patrimonio(patrimonio)
                    .numeroSerie(nsLimpo)
                    .modelo(modeloFinal)
                    .categoria(categoria)
                    .setorHospitalar(setorFinal)
                    .ipHostname(!item.isEmpty() ? item : "DHCP / Dinâmico")
                    .periodicidade(PeriodicidadeEnum.fromDescricao("Semestral"))
                    .statusPreventiva(concluidoNoCicloAtual ? StatusPReventivaEnum.CONCLUIDO : StatusPReventivaEnum.PENDENTE)
                    .statusAtivo(true)
                    .descricaoAlocacao(infoAlocacao.length() > 0 ? infoAlocacao.toString() : null)
                    .build();
            mapaPorPatrimonio.put(patKey, eq);
        } else {
            eq.setModelo(modeloFinal);
            eq.setCategoria(categoria);
            eq.setSetorHospitalar(setorFinal);
            if (!item.isEmpty()) {
                eq.setIpHostname(item);
            }
            if (nsLimpo != null) {
                eq.setNumeroSerie(nsLimpo);
            }
            if (infoAlocacao.length() > 0) {
                eq.setDescricaoAlocacao(infoAlocacao.toString());
            }
            eq.setStatusPreventiva(concluidoNoCicloAtual ? StatusPReventivaEnum.CONCLUIDO : StatusPReventivaEnum.PENDENTE);
        }

        equipamentoRepository.save(eq);
    }

    private boolean isPatrimonioGenerico(String valor) {
        if (valor == null || valor.isBlank()) return true;
        String norm = normalizar(valor);
        return norm.equals("s/p")
                || norm.equals("sp")
                || norm.equals("sem patrimonio")
                || norm.equals("s/n")
                || norm.equals("n/a")
                || norm.equals("-")
                || norm.equals("0")
                || norm.equals("nao possui")
                || norm.equals("indefinido");
    }

    private Row encontrarLinhaPorPatrimonio(Sheet sheet, int primeiraLinhaDados, int idxPatrimonio, String patAlvo) {
        Matcher matcher = PADRAO_SUFIXO_LINHA.matcher(patAlvo);
        if (matcher.matches()) {
            int rowIdx = Integer.parseInt(matcher.group(2)) - 1;
            if (rowIdx >= primeiraLinhaDados && rowIdx <= sheet.getLastRowNum()) {
                Row row = sheet.getRow(rowIdx);
                if (row != null) {
                    return row;
                }
            }
        }

        for (int r = primeiraLinhaDados; r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (row == null) continue;
            String patLinha = limparTexto(lerTexto(row.getCell(idxPatrimonio)));
            if (patLinha.equalsIgnoreCase(patAlvo)) {
                return row;
            }
        }
        return null;
    }

    private int encontrarProximaLinhaLivre(Sheet sheet, int primeiraLinhaDados, Map<String, Integer> colunas, int idxPatrimonio) {
        int ultimaLinhaComDados = primeiraLinhaDados - 1;
        for (int r = primeiraLinhaDados; r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (row == null) continue;
            String pat = limparTexto(lerTexto(row.getCell(idxPatrimonio)));
            String tipo = limparTexto(lerColuna(row, colunas.get("tipo")));
            String item = limparTexto(lerColuna(row, colunas.get("item")));
            if (!pat.isEmpty() || !tipo.isEmpty() || !item.isEmpty()) {
                ultimaLinhaComDados = r;
            }
        }
        return ultimaLinhaComDados + 1;
    }

    private CategoriaEquipamentoEnum mapearCategoriaPlanilha(String tipo) {
        if (tipo == null || tipo.isBlank()) return CategoriaEquipamentoEnum.OUTRO;
        String norm = normalizar(tipo);
        if (norm.contains("computador") || norm.contains("desktop") || norm.contains("notebook") || norm.contains("workstation") || norm.equals("pc")) {
            return CategoriaEquipamentoEnum.DESKTOP;
        }
        if (norm.contains("impressora") || norm.contains("multifuncional") || norm.contains("termica") || norm.contains("zebra")) {
            return CategoriaEquipamentoEnum.IMPRESSORA;
        }
        if (norm.contains("servidor") || norm.contains("switch") || norm.contains("roteador") || norm.contains("firewall")) {
            return CategoriaEquipamentoEnum.SERVIDOR;
        }
        return CategoriaEquipamentoEnum.fromCodigo(tipo);
    }

    private String converterCategoriaParaPlanilha(CategoriaEquipamentoEnum categoria) {
        if (categoria == null) return "Equipamento";
        return switch (categoria) {
            case DESKTOP -> "Computador";
            case IMPRESSORA -> "Impressora";
            case SERVIDOR -> "Servidor";
            case OUTRO -> "Periférico";
        };
    }

    // ==================== MÉTODOS AUXILIARES DE PLANILHA ====================

    private Row encontrarLinhaCabecalho(Sheet sheet) {
        int limiteBusca = Math.min(10, sheet.getLastRowNum());
        for (int r = 0; r <= limiteBusca; r++) {
            Row row = sheet.getRow(r);
            if (row == null) continue;
            for (Cell cell : row) {
                String texto = normalizar(lerTexto(cell));
                if (texto.contains("patrimonio")) {
                    return row;
                }
            }
        }
        return null;
    }

    private Map<String, Integer> mapearColunas(Row headerRow) {
        Map<String, Integer> map = new HashMap<>();
        for (Cell cell : headerRow) {
            String nome = normalizar(lerTexto(cell));
            int idx = cell.getColumnIndex();
            if (nome.equals("tipo")) map.put("tipo", idx);
            else if (nome.equals("item")) map.put("item", idx);
            else if (nome.equals("local")) map.put("local", idx);
            else if (nome.contains("patrimonio")) map.put("patrimonio", idx);
            else if (nome.equals("n/s") || nome.equals("ns")) map.put("ns", idx);
            else if (nome.startsWith("aquisicao")) map.put("aquisicao", idx);
            else if (nome.contains("nfe")) map.put("nfe", idx);
            else if (nome.startsWith("vida util")) map.put("vidaUtil", idx);
        }
        return map;
    }

    private List<ColunaSemestre> listarColunasSemestrais(Row headerRow) {
        List<ColunaSemestre> lista = new ArrayList<>();
        for (Cell cell : headerRow) {
            String cabecalhoNorm = extrairCabecalhoSemestreCelula(cell);
            if (cabecalhoNorm != null) {
                lista.add(new ColunaSemestre(cabecalhoNorm, cell.getColumnIndex()));
            }
        }
        return lista;
    }

    private int obterOuCriarColunaSemestre(Row headerRow, String cabecalhoSemestre) {
        int ultimaColunaPreenchida = 0;
        for (Cell cell : headerRow) {
            String texto = limparTexto(lerTexto(cell));
            if (!texto.isEmpty()) {
                ultimaColunaPreenchida = cell.getColumnIndex();
            }
            String cabecalhoNorm = extrairCabecalhoSemestreCelula(cell);
            if (cabecalhoSemestre.equalsIgnoreCase(cabecalhoNorm)) {
                return cell.getColumnIndex();
            }
        }

        int novoIdx = ultimaColunaPreenchida + 1;
        Cell novaHeader = headerRow.getCell(novoIdx);
        if (novaHeader == null) {
            novaHeader = headerRow.createCell(novoIdx);
        }
        Cell headerAnterior = headerRow.getCell(ultimaColunaPreenchida);
        if (headerAnterior != null) {
            novaHeader.setCellStyle(headerAnterior.getCellStyle());
        }
        novaHeader.setCellValue(cabecalhoSemestre);
        return novoIdx;
    }

    private String extrairCabecalhoSemestreCelula(Cell cell) {
        if (cell == null) return null;

        // Caso o Excel tenha salvo o cabeçalho (ex: dez/26) como célula de Data
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            LocalDateTime dt = cell.getLocalDateTimeCellValue();
            if (dt != null) {
                return calcularCabecalhoSemestre(dt.toLocalDate());
            }
        }

        String texto = limparTexto(lerTexto(cell))
                .toLowerCase()
                .replace(".", ""); // normaliza "dez./26" -> "dez/26"

        if (texto.matches("^(jun|dez)/\\d{2}$")) {
            return texto;
        }
        if (texto.matches("^(jun|dez)/20\\d{2}$")) {
            return texto.substring(0, 4) + texto.substring(6);
        }
        return null;
    }

    private void preencherCelulaComEstilo(Row destino, Row modelo, Integer colIdx, String valor) {
        if (colIdx == null) return;
        Cell cell = destino.getCell(colIdx);
        if (cell == null) {
            cell = destino.createCell(colIdx);
        }
        if (modelo != null && modelo.getCell(colIdx) != null) {
            cell.setCellStyle(modelo.getCell(colIdx).getCellStyle());
        }
        cell.setCellValue(valor != null ? valor : "");
    }

    private String calcularCabecalhoSemestre(LocalDate data) {
        String prefixo = data.getMonthValue() <= 6 ? "jun/" : "dez/";
        return prefixo + String.format("%02d", data.getYear() % 100);
    }

    private String lerColuna(Row row, Integer colIdx) {
        return colIdx == null ? "" : lerTexto(row.getCell(colIdx));
    }

    private String lerTexto(Cell cell) {
        if (cell == null) return "";
        return dataFormatter.formatCellValue(cell).trim();
    }

    private String limparTexto(String texto) {
        if (texto == null) return "";
        return texto.replace('\u00A0', ' ').trim();
    }

    private String normalizar(String texto) {
        return Normalizer.normalize(limparTexto(texto), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .trim();
    }
}