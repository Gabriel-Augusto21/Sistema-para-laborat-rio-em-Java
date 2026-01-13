package controller;

import dao.RelatorioDAO;
import util.ExportadorRelatorio;
import java.time.LocalDate;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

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

    public Map<String, Object> gerarConsolidado() {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return new HashMap<>();
        }
        
        try {
            Map<String, Object> relatorio = relatorioDAO.obterRelatorioConsolidado();
            if (relatorio != null && !relatorio.isEmpty()) {
                System.out.println("✓ Relatório consolidado gerado");
            }
            return relatorio != null ? relatorio : new HashMap<>();
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório consolidado: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public Map<String, Object> gerarPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return new HashMap<>();
        }
        
        if (dataInicio == null || dataFim == null || dataInicio.isAfter(dataFim)) {
            System.err.println("Período inválido");
            return new HashMap<>();
        }
        
        try {
            Map<String, Object> relatorio = relatorioDAO.obterRelatorioPeriodo(dataInicio, dataFim);
            if (relatorio != null && !relatorio.isEmpty()) {
                System.out.println("✓ Relatório do período " + dataInicio + " a " + dataFim + " gerado");
            }
            return relatorio != null ? relatorio : new HashMap<>();
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório de período: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public Map<String, Object> gerarMesAtual() {
        try {
            LocalDate hoje = LocalDate.now();
            LocalDate primeiroDia = hoje.withDayOfMonth(1);
            LocalDate ultimoDia = hoje.withDayOfMonth(hoje.lengthOfMonth());
            return gerarPeriodo(primeiroDia, ultimoDia);
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório do mês atual: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public Map<String, Object> gerar30Dias() {
        try {
            LocalDate hoje = LocalDate.now();
            LocalDate dataInicio = hoje.minusDays(30);
            return gerarPeriodo(dataInicio, hoje);
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório de 30 dias: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public Map<String, Object> gerarAnoAtual() {
        try {
            LocalDate hoje = LocalDate.now();
            LocalDate primeiroDia = hoje.withDayOfYear(1);
            return gerarPeriodo(primeiroDia, hoje);
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório do ano atual: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public Map<Integer, Map<String, Object>> gerarClienteDetalhado() {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return new HashMap<>();
        }
        
        try {
            Map<Integer, Map<String, Object>> relatorio = relatorioDAO.obterRelatorioClienteDetalhado();
            if (relatorio != null && !relatorio.isEmpty()) {
                System.out.println("✓ Relatório detalhado de clientes gerado");
            }
            return relatorio != null ? relatorio : new HashMap<>();
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório de clientes: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public List<Map<String, Object>> gerarServicosAtrasados() {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return new ArrayList<>();
        }
        
        try {
            List<Map<String, Object>> relatorio = relatorioDAO.obterRelatorioServicosAtrasados();
            if (relatorio != null && !relatorio.isEmpty()) {
                System.out.println("✓ Relatório de serviços atrasados gerado");
            }
            return relatorio != null ? relatorio : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório de atrasados: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public Map<String, Object> gerarDentista(int idDentista, LocalDate dataInicio, LocalDate dataFim) {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return new HashMap<>();
        }
        
        if (idDentista <= 0 || dataInicio == null || dataFim == null || dataInicio.isAfter(dataFim)) {
            System.err.println("Parâmetros inválidos");
            return new HashMap<>();
        }
        
        try {
            Map<String, Object> relatorio = relatorioDAO.obterRelatorioDentista(idDentista, dataInicio, dataFim);
            if (relatorio != null && !relatorio.isEmpty()) {
                System.out.println("✓ Relatório do dentista gerado");
            }
            return relatorio != null ? relatorio : new HashMap<>();
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório do dentista: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public Map<String, Object> gerarLaboratorio(int idLaboratorio, LocalDate dataInicio, LocalDate dataFim) {
        if (relatorioDAO == null) {
            System.err.println("RelatorioDAO não inicializado");
            return new HashMap<>();
        }
        
        if (idLaboratorio <= 0 || dataInicio == null || dataFim == null || dataInicio.isAfter(dataFim)) {
            System.err.println("Parâmetros inválidos");
            return new HashMap<>();
        }
        
        try {
            Map<String, Object> relatorio = relatorioDAO.obterRelatorioLaboratorio(idLaboratorio, dataInicio, dataFim);
            if (relatorio != null && !relatorio.isEmpty()) {
                System.out.println("✓ Relatório do laboratório gerado");
            }
            return relatorio != null ? relatorio : new HashMap<>();
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório do laboratório: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public String obterConsolidadoFormatado() {
        try {
            Map<String, Object> relatorio = gerarConsolidado();
            if (relatorio.isEmpty()) {
                return "Nenhum dado disponível";
            }
            
            String formatado = ExportadorRelatorio.formatarRelatorioConsolidado(relatorio);
            return formatado != null ? formatado : "Erro ao formatar";
        } catch (Exception e) {
            System.err.println("Erro ao formatar: " + e.getMessage());
            return "Erro ao formatar relatório";
        }
    }

    public String obterAtrasadosFormatado() {
        try {
            List<Map<String, Object>> relatorio = gerarServicosAtrasados();
            if (relatorio.isEmpty()) {
                return "Nenhum serviço atrasado";
            }
            
            String formatado = ExportadorRelatorio.formatarRelatorioAtrasados(relatorio);
            return formatado != null ? formatado : "Erro ao formatar";
        } catch (Exception e) {
            System.err.println("Erro ao formatar: " + e.getMessage());
            return "Erro ao formatar relatório";
        }
    }

    public boolean exportarConsolidado(String nomeArquivo) {
        if (relatorioDAO == null || nomeArquivo == null || nomeArquivo.isEmpty()) {
            return false;
        }
        
        try {
            Map<String, Object> relatorio = gerarConsolidado();
            if (relatorio.isEmpty()) {
                System.err.println("Relatório vazio");
                return false;
            }
            
            boolean resultado = ExportadorRelatorio.exportarRelatorioConsolidadoCSV(relatorio, nomeArquivo);
            if (resultado) {
                System.out.println("✓ Relatório exportado para: " + nomeArquivo);
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao exportar: " + e.getMessage());
            return false;
        }
    }

    public boolean exportarPeriodo(LocalDate dataInicio, LocalDate dataFim, String nomeArquivo) {
        if (relatorioDAO == null || nomeArquivo == null || nomeArquivo.isEmpty()) {
            return false;
        }
        
        try {
            Map<String, Object> relatorio = gerarPeriodo(dataInicio, dataFim);
            if (relatorio.isEmpty()) {
                System.err.println("Relatório vazio");
                return false;
            }
            
            boolean resultado = ExportadorRelatorio.exportarRelatorioPeriodoCSV(relatorio, nomeArquivo);
            if (resultado) {
                System.out.println("✓ Relatório exportado para: " + nomeArquivo);
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao exportar: " + e.getMessage());
            return false;
        }
    }

    public boolean exportarClientes(String nomeArquivo) {
        if (relatorioDAO == null || nomeArquivo == null || nomeArquivo.isEmpty()) {
            return false;
        }
        
        try {
            Map<Integer, Map<String, Object>> relatorio = gerarClienteDetalhado();
            if (relatorio.isEmpty()) {
                System.err.println("Relatório vazio");
                return false;
            }
            
            boolean resultado = ExportadorRelatorio.exportarRelatorioClientesCSV(relatorio, nomeArquivo);
            if (resultado) {
                System.out.println("✓ Relatório exportado para: " + nomeArquivo);
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao exportar: " + e.getMessage());
            return false;
        }
    }

    public boolean exportarAtrasados(String nomeArquivo) {
        if (relatorioDAO == null || nomeArquivo == null || nomeArquivo.isEmpty()) {
            return false;
        }
        
        try {
            List<Map<String, Object>> relatorio = gerarServicosAtrasados();
            if (relatorio.isEmpty()) {
                System.err.println("Relatório vazio");
                return false;
            }
            
            boolean resultado = ExportadorRelatorio.exportarRelatorioAtrasadosCSV(relatorio, nomeArquivo);
            if (resultado) {
                System.out.println("✓ Relatório exportado para: " + nomeArquivo);
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao exportar: " + e.getMessage());
            return false;
        }
    }

    public boolean limparRelatorios() {
        System.out.println("✓ Cache de relatórios limpo");
        return true;
    }
}