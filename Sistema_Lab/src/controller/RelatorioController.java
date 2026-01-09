package controller;

import dao.RelatorioDAO;
import util.ExportadorRelatorio;
import java.time.LocalDate;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Controller para Relatórios
 * @author Laboratório de Próteses
 */
public class RelatorioController {
    private RelatorioDAO relatorioDAO;

    public RelatorioController() {
        try {
            this.relatorioDAO = new RelatorioDAO();
        } catch (Exception e) {
            System.err.println("Erro ao inicializar RelatorioDAO: " + e.getMessage());
            this.relatorioDAO = null;
        }
    }

    public Map<String, Object> gerarRelatorioConsolidado() {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return new HashMap<>();
        }
        
        try {
            Map<String, Object> relatorio = relatorioDAO.obterRelatorioConsolidado();
            return relatorio != null ? relatorio : new HashMap<>();
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório consolidado: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public Map<String, Object> gerarRelatorioPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return new HashMap<>();
        }
        
        try {
            validarPeriodo(dataInicio, dataFim);
            
            Map<String, Object> relatorio = relatorioDAO.obterRelatorioPeriodo(dataInicio, dataFim);
            return relatorio != null ? relatorio : new HashMap<>();
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório de período: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public Map<Integer, Map<String, Object>> gerarRelatorioClienteDetalhado() {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return new HashMap<>();
        }
        
        try {
            Map<Integer, Map<String, Object>> relatorio = relatorioDAO.obterRelatorioClienteDetalhado();
            return relatorio != null ? relatorio : new HashMap<>();
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório detalhado de clientes: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public List<Map<String, Object>> gerarRelatorioServicosAtrasados() {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return new ArrayList<>();
        }
        
        try {
            List<Map<String, Object>> relatorio = relatorioDAO.obterRelatorioServicosAtrasados();
            return relatorio != null ? relatorio : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório de serviços atrasados: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public Map<String, Object> gerarRelatorioDentista(int idDentista, LocalDate dataInicio, LocalDate dataFim) {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return new HashMap<>();
        }
        
        if (idDentista <= 0) {
            System.err.println("ID do dentista inválido");
            return new HashMap<>();
        }
        
        try {
            validarPeriodo(dataInicio, dataFim);
            
            Map<String, Object> relatorio = relatorioDAO.obterRelatorioDentista(idDentista, dataInicio, dataFim);
            return relatorio != null ? relatorio : new HashMap<>();
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório do dentista: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public Map<String, Object> gerarRelatorioLaboratorio(int idLaboratorio, LocalDate dataInicio, LocalDate dataFim) {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return new HashMap<>();
        }
        
        if (idLaboratorio <= 0) {
            System.err.println("ID do laboratório inválido");
            return new HashMap<>();
        }
        
        try {
            validarPeriodo(dataInicio, dataFim);
            
            Map<String, Object> relatorio = relatorioDAO.obterRelatorioLaboratorio(idLaboratorio, dataInicio, dataFim);
            return relatorio != null ? relatorio : new HashMap<>();
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório do laboratório: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public Map<String, Object> gerarRelatorioMesAtual() {
        try {
            LocalDate hoje = LocalDate.now();
            LocalDate primeiroDia = hoje.withDayOfMonth(1);
            LocalDate ultimoDia = hoje.withDayOfMonth(hoje.lengthOfMonth());
            
            return gerarRelatorioPeriodo(primeiroDia, ultimoDia);
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório do mês atual: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public Map<String, Object> gerarRelatorio30Dias() {
        try {
            LocalDate hoje = LocalDate.now();
            LocalDate dataInicio = hoje.minusDays(30);
            
            return gerarRelatorioPeriodo(dataInicio, hoje);
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório de 30 dias: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public Map<String, Object> gerarRelatorioAnoAtual() {
        try {
            LocalDate hoje = LocalDate.now();
            LocalDate primeiroDia = hoje.withDayOfYear(1);
            
            return gerarRelatorioPeriodo(primeiroDia, hoje);
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório do ano atual: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public boolean exportarRelatorioConsolidado(String nomeArquivo) {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return false;
        }
        
        if (nomeArquivo == null || nomeArquivo.isEmpty()) {
            System.err.println("Nome do arquivo não pode ser vazio");
            return false;
        }
        
        try {
            Map<String, Object> relatorio = gerarRelatorioConsolidado();
            if (relatorio.isEmpty()) {
                System.err.println("Relatório vazio");
                return false;
            }
            
            return ExportadorRelatorio.exportarRelatorioConsolidadoCSV(relatorio, nomeArquivo);
        } catch (Exception e) {
            System.err.println("Erro ao exportar relatório consolidado: " + e.getMessage());
            return false;
        }
    }

    public boolean exportarRelatorioPeriodo(LocalDate dataInicio, LocalDate dataFim, String nomeArquivo) {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return false;
        }
        
        if (nomeArquivo == null || nomeArquivo.isEmpty()) {
            System.err.println("Nome do arquivo não pode ser vazio");
            return false;
        }
        
        try {
            validarPeriodo(dataInicio, dataFim);
            
            Map<String, Object> relatorio = gerarRelatorioPeriodo(dataInicio, dataFim);
            if (relatorio.isEmpty()) {
                System.err.println("Relatório vazio");
                return false;
            }
            
            return ExportadorRelatorio.exportarRelatorioPeriodoCSV(relatorio, nomeArquivo);
        } catch (Exception e) {
            System.err.println("Erro ao exportar relatório de período: " + e.getMessage());
            return false;
        }
    }

    public boolean exportarRelatorioClientes(String nomeArquivo) {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return false;
        }
        
        if (nomeArquivo == null || nomeArquivo.isEmpty()) {
            System.err.println("Nome do arquivo não pode ser vazio");
            return false;
        }
        
        try {
            Map<Integer, Map<String, Object>> relatorio = gerarRelatorioClienteDetalhado();
            if (relatorio.isEmpty()) {
                System.err.println("Relatório vazio");
                return false;
            }
            
            return ExportadorRelatorio.exportarRelatorioClientesCSV(relatorio, nomeArquivo);
        } catch (Exception e) {
            System.err.println("Erro ao exportar relatório de clientes: " + e.getMessage());
            return false;
        }
    }

    public boolean exportarRelatorioAtrasados(String nomeArquivo) {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return false;
        }
        
        if (nomeArquivo == null || nomeArquivo.isEmpty()) {
            System.err.println("Nome do arquivo não pode ser vazio");
            return false;
        }
        
        try {
            List<Map<String, Object>> relatorio = gerarRelatorioServicosAtrasados();
            if (relatorio.isEmpty()) {
                System.err.println("Relatório vazio");
                return false;
            }
            
            return ExportadorRelatorio.exportarRelatorioAtrasadosCSV(relatorio, nomeArquivo);
        } catch (Exception e) {
            System.err.println("Erro ao exportar relatório de atrasados: " + e.getMessage());
            return false;
        }
    }

    public String obterRelatorioConsolidadoFormatado() {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return "Erro ao gerar relatório";
        }
        
        try {
            Map<String, Object> relatorio = gerarRelatorioConsolidado();
            
            if (relatorio == null || relatorio.isEmpty()) {
                return "Nenhum dado disponível";
            }
            
            String formatado = ExportadorRelatorio.formatarRelatorioConsolidado(relatorio);
            return formatado != null ? formatado : "Erro ao formatar relatório";
        } catch (Exception e) {
            System.err.println("Erro ao formatar relatório consolidado: " + e.getMessage());
            return "Erro ao formatar relatório";
        }
    }

    public String obterRelatorioAtrasadosFormatado() {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return "Erro ao gerar relatório";
        }
        
        try {
            List<Map<String, Object>> relatorio = gerarRelatorioServicosAtrasados();
            
            if (relatorio == null || relatorio.isEmpty()) {
                return "Nenhum serviço atrasado";
            }
            
            String formatado = ExportadorRelatorio.formatarRelatorioAtrasados(relatorio);
            return formatado != null ? formatado : "Erro ao formatar relatório";
        } catch (Exception e) {
            System.err.println("Erro ao formatar relatório de atrasados: " + e.getMessage());
            return "Erro ao formatar relatório";
        }
    }

    private void validarPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio == null || dataFim == null) {
            throw new IllegalArgumentException("Datas não podem ser nulas");
        }
        if (dataInicio.isAfter(dataFim)) {
            throw new IllegalArgumentException("Data de início não pode ser posterior à data de fim");
        }
    }
}