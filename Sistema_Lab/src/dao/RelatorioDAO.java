package dao;

import java.sql.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO para geração de Relatórios
 * @author Laboratório de Próteses
 */
public class RelatorioDAO {
    private ConexaoDB conexaoDB;

    public RelatorioDAO() {
        this.conexaoDB = ConexaoDB.getInstance();
    }

    /**
     * Gera relatório consolidado com informações gerais do sistema
     */
    public Map<String, Object> obterRelatorioConsolidado() {
        Map<String, Object> relatorio = new HashMap<>();
        
        try {
            // Total de serviços
            int totalServicos = contarServicos();
            relatorio.put("totalServicos", totalServicos);
            
            // Serviços por status
            relatorio.put("servicos_entregues", contarServicosPorStatus("Entregue"));
            relatorio.put("servicos_em_producao", contarServicosPorStatus("Em producao"));
            relatorio.put("servicos_recebidos", contarServicosPorStatus("Recebido"));
            relatorio.put("servicos_finalizados", contarServicosPorStatus("Finalizado"));
            
            // Serviços atrasados
            int atrasados = contarServicosAtrasados();
            relatorio.put("servicos_atrasados", atrasados);
            
            // Faturamento
            BigDecimal faturamento = obterFaturamentoTotal();
            relatorio.put("faturamento_total", faturamento != null ? faturamento : BigDecimal.ZERO);
            
            BigDecimal faturamentoPago = obterFaturamentoPago();
            relatorio.put("faturamento_pago", faturamentoPago != null ? faturamentoPago : BigDecimal.ZERO);
            
            BigDecimal pendente = faturamento != null && faturamentoPago != null ? 
                faturamento.subtract(faturamentoPago) : BigDecimal.ZERO;
            relatorio.put("faturamento_pendente", pendente);
            
            // Totais de clientes e pacientes
            relatorio.put("totalClientes", contarClientes());
            relatorio.put("totalPacientes", contarPacientes());
            
            // Percentual de entrega
            double percentualEntrega = totalServicos > 0 ? 
                (contarServicosPorStatus("Entregue") * 100.0 / totalServicos) : 0;
            relatorio.put("percentualEntrega", percentualEntrega);
            
            // Data do relatório
            relatorio.put("dataRelatorio", LocalDate.now());
            
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório consolidado: " + e.getMessage());
        }
        
        return relatorio;
    }

    /**
     * Gera relatório de um período específico
     */
    public Map<String, Object> obterRelatorioPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        Map<String, Object> relatorio = new HashMap<>();
        
        try {
            String sql = "SELECT COUNT(*) as total, status FROM servicos " +
                        "WHERE data_entrada BETWEEN ? AND ? GROUP BY status";
            
            try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
                stmt.setObject(1, dataInicio);
                stmt.setObject(2, dataFim);
                
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    String status = rs.getString("status");
                    int total = rs.getInt("total");
                    relatorio.put("servicos_" + (status != null ? status.toLowerCase().replace(" ", "_") : "indefinido"), total);
                }
            }
            
            // Faturamento do período
            sql = "SELECT SUM(valor_servico) as total_faturamento, SUM(valor_pago) as total_pago FROM servicos " +
                  "WHERE data_entrada BETWEEN ? AND ?";
            try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
                stmt.setObject(1, dataInicio);
                stmt.setObject(2, dataFim);
                
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    BigDecimal totalFat = rs.getBigDecimal("total_faturamento");
                    BigDecimal totalPago = rs.getBigDecimal("total_pago");
                    
                    relatorio.put("faturamento_periodo", totalFat != null ? totalFat : BigDecimal.ZERO);
                    relatorio.put("faturamento_pago_periodo", totalPago != null ? totalPago : BigDecimal.ZERO);
                }
            }
            
            // Serviços atrasados no período
            sql = "SELECT COUNT(*) as total FROM servicos WHERE data_saida IS NULL AND " +
                  "data_prevista_saida < CURRENT_DATE AND data_entrada BETWEEN ? AND ?";
            try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
                stmt.setObject(1, dataInicio);
                stmt.setObject(2, dataFim);
                
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    relatorio.put("servicos_atrasados_periodo", rs.getInt("total"));
                }
            }
            
            relatorio.put("dataInicio", dataInicio);
            relatorio.put("dataFim", dataFim);
            
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório de período: " + e.getMessage());
        }
        
        return relatorio;
    }

    /**
     * Gera relatório detalhado por cliente
     */
    public Map<Integer, Map<String, Object>> obterRelatorioClienteDetalhado() {
        Map<Integer, Map<String, Object>> relatorio = new HashMap<>();
        
        try {
            String sql = "SELECT c.id, c.nome, c.tipo, COUNT(s.id) as total_servicos, " +
                        "SUM(CASE WHEN s.status = 'Entregue' THEN 1 ELSE 0 END) as servicos_entregues, " +
                        "SUM(CASE WHEN s.data_saida IS NULL AND s.data_prevista_saida < CURRENT_DATE THEN 1 ELSE 0 END) as servicos_atrasados, " +
                        "SUM(s.valor_servico) as faturamento_total, " +
                        "SUM(s.valor_pago) as faturamento_pago " +
                        "FROM clientes c LEFT JOIN servicos s ON (c.id = s.id_dentista OR c.id = s.id_laboratorio) " +
                        "WHERE c.ativo = true GROUP BY c.id, c.nome, c.tipo ORDER BY c.nome";
            
            try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
                ResultSet rs = stmt.executeQuery();
                
                while (rs.next()) {
                    int idCliente = rs.getInt("id");
                    Map<String, Object> dados = new HashMap<>();
                    
                    dados.put("id", idCliente);
                    dados.put("nome", rs.getString("nome"));
                    dados.put("tipo", rs.getString("tipo"));
                    dados.put("total_servicos", rs.getInt("total_servicos"));
                    dados.put("servicos_entregues", rs.getInt("servicos_entregues"));
                    dados.put("servicos_atrasados", rs.getInt("servicos_atrasados"));
                    dados.put("faturamento_total", rs.getBigDecimal("faturamento_total") != null ? 
                        rs.getBigDecimal("faturamento_total") : BigDecimal.ZERO);
                    dados.put("faturamento_pago", rs.getBigDecimal("faturamento_pago") != null ? 
                        rs.getBigDecimal("faturamento_pago") : BigDecimal.ZERO);
                    
                    relatorio.put(idCliente, dados);
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório detalhado de clientes: " + e.getMessage());
        }
        
        return relatorio;
    }

    /**
     * Gera lista de serviços atrasados
     */
    public List<Map<String, Object>> obterRelatorioServicosAtrasados() {
        List<Map<String, Object>> servicos = new ArrayList<>();
        
        try {
            String sql = "SELECT s.id, s.tipo_protese, s.material, s.status, s.data_entrada, " +
                        "s.data_prevista_saida, CURRENT_DATE - s.data_prevista_saida as dias_atraso, " +
                        "c1.nome as dentista_nome, c1.cro as dentista_cro, " +
                        "c2.nome as laboratorio_nome, p.nome as paciente_nome " +
                        "FROM servicos s " +
                        "LEFT JOIN clientes c1 ON s.id_dentista = c1.id " +
                        "LEFT JOIN clientes c2 ON s.id_laboratorio = c2.id " +
                        "LEFT JOIN pacientes p ON s.id_paciente = p.id " +
                        "WHERE s.data_saida IS NULL AND s.data_prevista_saida < CURRENT_DATE " +
                        "ORDER BY s.data_prevista_saida ASC";
            
            try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
                ResultSet rs = stmt.executeQuery();
                
                while (rs.next()) {
                    Map<String, Object> dados = new HashMap<>();
                    
                    dados.put("id", rs.getInt("id"));
                    dados.put("tipo_protese", rs.getString("tipo_protese"));
                    dados.put("material", rs.getString("material"));
                    dados.put("status", rs.getString("status"));
                    dados.put("data_entrada", rs.getObject("data_entrada", LocalDate.class));
                    dados.put("data_prevista_saida", rs.getObject("data_prevista_saida", LocalDate.class));
                    dados.put("dias_atraso", rs.getLong("dias_atraso"));
                    dados.put("dentista_nome", rs.getString("dentista_nome"));
                    dados.put("dentista_cro", rs.getString("dentista_cro"));
                    dados.put("laboratorio_nome", rs.getString("laboratorio_nome"));
                    dados.put("paciente_nome", rs.getString("paciente_nome"));
                    
                    servicos.add(dados);
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório de serviços atrasados: " + e.getMessage());
        }
        
        return servicos;
    }

    /**
     * Gera relatório de um dentista específico
     */
    public Map<String, Object> obterRelatorioDentista(int idDentista, LocalDate dataInicio, LocalDate dataFim) {
        Map<String, Object> relatorio = new HashMap<>();
        
        try {
            // Informações do dentista
            String sql = "SELECT nome, cro, telefone, email FROM clientes WHERE id = ? AND tipo = 'dentista'";
            try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
                stmt.setInt(1, idDentista);
                ResultSet rs = stmt.executeQuery();
                
                if (rs.next()) {
                    relatorio.put("dentista_nome", rs.getString("nome"));
                    relatorio.put("dentista_cro", rs.getString("cro"));
                    relatorio.put("dentista_telefone", rs.getString("telefone"));
                    relatorio.put("dentista_email", rs.getString("email"));
                }
            }
            
            // Serviços do dentista no período
            sql = "SELECT COUNT(*) as total, status FROM servicos WHERE id_dentista = ? " +
                  "AND data_entrada BETWEEN ? AND ? GROUP BY status";
            try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
                stmt.setInt(1, idDentista);
                stmt.setObject(2, dataInicio);
                stmt.setObject(3, dataFim);
                
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    String status = rs.getString("status");
                    int total = rs.getInt("total");
                    relatorio.put("servicos_" + (status != null ? status.toLowerCase().replace(" ", "_") : "indefinido"), total);
                }
            }
            
            // Faturamento do dentista
            sql = "SELECT SUM(valor_servico) as total_faturamento, SUM(valor_pago) as total_pago " +
                  "FROM servicos WHERE id_dentista = ? AND data_entrada BETWEEN ? AND ?";
            try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
                stmt.setInt(1, idDentista);
                stmt.setObject(2, dataInicio);
                stmt.setObject(3, dataFim);
                
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    BigDecimal totalFat = rs.getBigDecimal("total_faturamento");
                    BigDecimal totalPago = rs.getBigDecimal("total_pago");
                    
                    relatorio.put("faturamento_dentista", totalFat != null ? totalFat : BigDecimal.ZERO);
                    relatorio.put("faturamento_pago_dentista", totalPago != null ? totalPago : BigDecimal.ZERO);
                }
            }
            
            relatorio.put("dataInicio", dataInicio);
            relatorio.put("dataFim", dataFim);
            
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório do dentista: " + e.getMessage());
        }
        
        return relatorio;
    }

    /**
     * Gera relatório de um laboratório específico
     */
    public Map<String, Object> obterRelatorioLaboratorio(int idLaboratorio, LocalDate dataInicio, LocalDate dataFim) {
        Map<String, Object> relatorio = new HashMap<>();
        
        try {
            // Informações do laboratório
            String sql = "SELECT nome, cro, telefone, email FROM clientes WHERE id = ? AND tipo = 'laboratorio'";
            try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
                stmt.setInt(1, idLaboratorio);
                ResultSet rs = stmt.executeQuery();
                
                if (rs.next()) {
                    relatorio.put("laboratorio_nome", rs.getString("nome"));
                    relatorio.put("laboratorio_cnpj", rs.getString("cro"));
                    relatorio.put("laboratorio_telefone", rs.getString("telefone"));
                    relatorio.put("laboratorio_email", rs.getString("email"));
                }
            }
            
            // Serviços do laboratório no período
            sql = "SELECT COUNT(*) as total, status FROM servicos WHERE id_laboratorio = ? " +
                  "AND data_entrada BETWEEN ? AND ? GROUP BY status";
            try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
                stmt.setInt(1, idLaboratorio);
                stmt.setObject(2, dataInicio);
                stmt.setObject(3, dataFim);
                
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    String status = rs.getString("status");
                    int total = rs.getInt("total");
                    relatorio.put("servicos_" + (status != null ? status.toLowerCase().replace(" ", "_") : "indefinido"), total);
                }
            }
            
            // Faturamento do laboratório
            sql = "SELECT SUM(valor_servico) as total_faturamento, SUM(valor_pago) as total_pago " +
                  "FROM servicos WHERE id_laboratorio = ? AND data_entrada BETWEEN ? AND ?";
            try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
                stmt.setInt(1, idLaboratorio);
                stmt.setObject(2, dataInicio);
                stmt.setObject(3, dataFim);
                
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    BigDecimal totalFat = rs.getBigDecimal("total_faturamento");
                    BigDecimal totalPago = rs.getBigDecimal("total_pago");
                    
                    relatorio.put("faturamento_laboratorio", totalFat != null ? totalFat : BigDecimal.ZERO);
                    relatorio.put("faturamento_pago_laboratorio", totalPago != null ? totalPago : BigDecimal.ZERO);
                }
            }
            
            relatorio.put("dataInicio", dataInicio);
            relatorio.put("dataFim", dataFim);
            
        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório do laboratório: " + e.getMessage());
        }
        
        return relatorio;
    }

    /**
     * Conta total de serviços
     */
    private int contarServicos() {
        String sql = "SELECT COUNT(*) as total FROM servicos";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao contar serviços: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Conta serviços por status
     */
    private int contarServicosPorStatus(String status) {
        String sql = "SELECT COUNT(*) as total FROM servicos WHERE status = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao contar serviços por status: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Conta serviços atrasados
     */
    private int contarServicosAtrasados() {
        String sql = "SELECT COUNT(*) as total FROM servicos WHERE data_saida IS NULL AND data_prevista_saida < CURRENT_DATE";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao contar serviços atrasados: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Obtém faturamento total
     */
    private BigDecimal obterFaturamentoTotal() {
        String sql = "SELECT SUM(valor_servico) as total FROM servicos";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal("total");
                return total != null ? total : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter faturamento total: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    /**
     * Obtém faturamento pago
     */
    private BigDecimal obterFaturamentoPago() {
        String sql = "SELECT SUM(valor_pago) as total FROM servicos";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal("total");
                return total != null ? total : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter faturamento pago: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    /**
     * Conta total de clientes ativos
     */
    private int contarClientes() {
        String sql = "SELECT COUNT(*) as total FROM clientes WHERE ativo = true";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao contar clientes: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Conta total de pacientes ativos
     */
    private int contarPacientes() {
        String sql = "SELECT COUNT(*) as total FROM pacientes WHERE ativo = true";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao contar pacientes: " + e.getMessage());
        }
        return 0;
    }
}