package util;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;
import java.util.List;

/**
 * Utilitário para exportar relatórios em CSV e texto
 * @author Laboratório de Próteses
 */
public class ExportadorRelatorio {

    /**
     * Exporta relatório consolidado para CSV
     */
    public static boolean exportarRelatorioConsolidadoCSV(Map<String, Object> relatorio, String nomeArquivo) {
        try (FileWriter writer = new FileWriter(nomeArquivo)) {
            writer.write("RELATÓRIO CONSOLIDADO DO LABORATÓRIO\n");
            writer.write("Data do Relatório: " + relatorio.get("dataRelatorio") + "\n\n");
            
            writer.write("RESUMO GERAL\n");
            writer.write("Total de Serviços," + relatorio.get("totalServicos") + "\n");
            writer.write("Serviços Entregues," + relatorio.get("servicos_entregues") + "\n");
            writer.write("Serviços em Andamento," + relatorio.get("servicos_andamento") + "\n");
            writer.write("Serviços Atrasados," + relatorio.get("servicos_atrasados") + "\n");
            writer.write("Total de Clientes," + relatorio.get("totalClientes") + "\n");
            writer.write("Total de Pacientes," + relatorio.get("totalPacientes") + "\n\n");
            
            writer.write("FATURAMENTO\n");
            writer.write("Faturamento Total,R$ " + relatorio.get("faturamento_total") + "\n");
            writer.write("Faturamento Pago,R$ " + relatorio.get("faturamento_pago") + "\n");
            writer.write("Faturamento Pendente,R$ " + relatorio.get("faturamento_pendente") + "\n\n");
            
            writer.write("INDICADORES\n");
            writer.write("% de Entrega," + String.format("%.1f%%", relatorio.get("percentualEntrega")) + "\n");
            
            System.out.println("✓ Relatório exportado para: " + nomeArquivo);
            return true;
        } catch (IOException e) {
            System.err.println("Erro ao exportar relatório: " + e.getMessage());
            return false;
        }
    }

    /**
     * Exporta relatório de período para CSV
     */
    public static boolean exportarRelatorioPeriodoCSV(Map<String, Object> relatorio, String nomeArquivo) {
        try (FileWriter writer = new FileWriter(nomeArquivo)) {
            writer.write("RELATÓRIO DE PERÍODO\n");
            writer.write("Período: " + relatorio.get("dataInicio") + " a " + relatorio.get("dataFim") + "\n\n");
            
            writer.write("SERVIÇOS\n");
            writer.write("Recebidos," + relatorio.getOrDefault("servicos_recebido", 0) + "\n");
            writer.write("Em Produção," + relatorio.getOrDefault("servicos_em producao", 0) + "\n");
            writer.write("Finalizados," + relatorio.getOrDefault("servicos_finalizado", 0) + "\n");
            writer.write("Entregues," + relatorio.getOrDefault("servicos_entregue", 0) + "\n\n");
            
            writer.write("FATURAMENTO\n");
            writer.write("Faturamento Total,R$ " + relatorio.get("faturamento_periodo") + "\n");
            
            System.out.println("✓ Relatório exportado para: " + nomeArquivo);
            return true;
        } catch (IOException e) {
            System.err.println("Erro ao exportar relatório: " + e.getMessage());
            return false;
        }
    }

    /**
     * Exporta relatório de clientes para CSV
     */
    public static boolean exportarRelatorioClientesCSV(Map<Integer, Map<String, Object>> relatorio, String nomeArquivo) {
        try (FileWriter writer = new FileWriter(nomeArquivo)) {
            writer.write("ID,Nome,Tipo,Total de Serviços,Serviços Entregues,Faturamento\n");
            
            for (Map.Entry<Integer, Map<String, Object>> entrada : relatorio.entrySet()) {
                Map<String, Object> dados = entrada.getValue();
                writer.write(entrada.getKey() + "," +
                           dados.get("nome") + "," +
                           dados.get("tipo") + "," +
                           dados.get("total_servicos") + "," +
                           dados.get("servicos_entregues") + "," +
                           "R$ " + dados.get("faturamento") + "\n");
            }
            
            System.out.println("✓ Relatório exportado para: " + nomeArquivo);
            return true;
        } catch (IOException e) {
            System.err.println("Erro ao exportar relatório: " + e.getMessage());
            return false;
        }
    }

    /**
     * Exporta relatório de atrasados para CSV
     */
    public static boolean exportarRelatorioAtrasadosCSV(List<Map<String, Object>> atrasados, String nomeArquivo) {
        try (FileWriter writer = new FileWriter(nomeArquivo)) {
            writer.write("ID,Tipo de Prótese,Data de Entrada,Data Prevista,Dentista,Laboratório,Paciente,Dias de Atraso\n");
            
            for (Map<String, Object> registro : atrasados) {
                writer.write(registro.get("id") + "," +
                           registro.get("tipo_protese") + "," +
                           registro.get("data_entrada") + "," +
                           registro.get("data_prevista_saida") + "," +
                           registro.get("dentista") + "," +
                           registro.get("laboratorio") + "," +
                           registro.get("paciente") + "," +
                           registro.get("dias_atraso") + "\n");
            }
            
            System.out.println("✓ Relatório exportado para: " + nomeArquivo);
            return true;
        } catch (IOException e) {
            System.err.println("Erro ao exportar relatório: " + e.getMessage());
            return false;
        }
    }

    /**
     * Exporta relatório em texto formatado
     */
    public static String formatarRelatorioConsolidado(Map<String, Object> relatorio) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("╔════════════════════════════════════════════════════════════╗\n");
        sb.append("║     RELATÓRIO CONSOLIDADO DO LABORATÓRIO                  ║\n");
        sb.append("╚════════════════════════════════════════════════════════════╝\n\n");
        
        sb.append("Data do Relatório: ").append(relatorio.get("dataRelatorio")).append("\n\n");
        
        sb.append("RESUMO GERAL\n");
        sb.append("────────────────────────────────────────\n");
        sb.append("Total de Serviços: ").append(relatorio.get("totalServicos")).append("\n");
        sb.append("  • Entregues: ").append(relatorio.get("servicos_entregues")).append("\n");
        sb.append("  • Em Andamento: ").append(relatorio.get("servicos_andamento")).append("\n");
        sb.append("  • Finalizados: ").append(relatorio.get("servicos_finalizados")).append("\n");
        sb.append("  • Atrasados: ").append(relatorio.get("servicos_atrasados")).append("\n\n");
        
        sb.append("Total de Clientes: ").append(relatorio.get("totalClientes")).append("\n");
        sb.append("Total de Pacientes: ").append(relatorio.get("totalPacientes")).append("\n\n");
        
        sb.append("FATURAMENTO\n");
        sb.append("────────────────────────────────────────\n");
        sb.append("Faturamento Total: R$ ").append(relatorio.get("faturamento_total")).append("\n");
        sb.append("Faturamento Pago: R$ ").append(relatorio.get("faturamento_pago")).append("\n");
        sb.append("Faturamento Pendente: R$ ").append(relatorio.get("faturamento_pendente")).append("\n\n");
        
        sb.append("INDICADORES\n");
        sb.append("────────────────────────────────────────\n");
        sb.append("% de Entrega: ").append(String.format("%.1f%%", relatorio.get("percentualEntrega"))).append("\n\n");
        
        return sb.toString();
    }

    /**
     * Exporta relatório de atrasados em texto formatado
     */
    public static String formatarRelatorioAtrasados(List<Map<String, Object>> atrasados) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("╔════════════════════════════════════════════════════════════╗\n");
        sb.append("║           RELATÓRIO DE SERVIÇOS ATRASADOS                  ║\n");
        sb.append("╚════════════════════════════════════════════════════════════╝\n\n");
        
        sb.append("Total de Atrasados: ").append(atrasados.size()).append("\n\n");
        
        for (Map<String, Object> registro : atrasados) {
            sb.append("Serviço #").append(registro.get("id")).append("\n");
            sb.append("  Tipo: ").append(registro.get("tipo_protese")).append("\n");
            sb.append("  Dentista: ").append(registro.get("dentista")).append("\n");
            sb.append("  Laboratório: ").append(registro.get("laboratorio")).append("\n");
            sb.append("  Paciente: ").append(registro.get("paciente")).append("\n");
            sb.append("  Dias de Atraso: ").append(registro.get("dias_atraso")).append("\n");
            sb.append("  Data Prevista: ").append(registro.get("data_prevista_saida")).append("\n\n");
        }
        
        return sb.toString();
    }
}