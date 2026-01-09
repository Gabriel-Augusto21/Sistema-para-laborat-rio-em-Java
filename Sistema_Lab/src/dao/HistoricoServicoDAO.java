package dao;

import model.HistoricoServico;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para gerenciar histórico de serviços
 * @author Laboratório de Próteses
 */
public class HistoricoServicoDAO {
    private Connection conexao;

    public HistoricoServicoDAO() {
        this.conexao = ConexaoDB.getInstance().getConexao();
    }

    /**
     * Insere uma nova alteração no histórico
     */
    public int inserir(HistoricoServico historico) {
        String sql = "INSERT INTO historico_servicos (id_servico, campo_alterado, valor_anterior, " +
                     "valor_novo, tipo_alteracao, observacoes) VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        
        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setInt(1, historico.getIdServico());
            pstmt.setString(2, historico.getCampoAlterado());
            pstmt.setString(3, historico.getValorAnterior());
            pstmt.setString(4, historico.getValorNovo());
            pstmt.setString(5, historico.getTipoAlteracao());
            pstmt.setString(6, historico.getObservacoes());
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao inserir histórico: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Lista o histórico de um serviço
     */
    public List<HistoricoServico> listarPorServico(int idServico) {
        List<HistoricoServico> historicos = new ArrayList<>();
        String sql = "SELECT * FROM historico_servicos WHERE id_servico = ? ORDER BY data_alteracao DESC";
        
        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setInt(1, idServico);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                historicos.add(maperarResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar histórico: " + e.getMessage());
        }
        return historicos;
    }

    /**
     * Busca histórico por tipo de alteração
     */
    public List<HistoricoServico> listarPorTipo(int idServico, String tipoAlteracao) {
        List<HistoricoServico> historicos = new ArrayList<>();
        String sql = "SELECT * FROM historico_servicos WHERE id_servico = ? AND tipo_alteracao = ? ORDER BY data_alteracao DESC";
        
        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setInt(1, idServico);
            pstmt.setString(2, tipoAlteracao);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                historicos.add(maperarResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar histórico por tipo: " + e.getMessage());
        }
        return historicos;
    }

    /**
     * Deleta histórico de um serviço
     */
    public boolean deletarPorServico(int idServico) {
        String sql = "DELETE FROM historico_servicos WHERE id_servico = ?";
        
        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setInt(1, idServico);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao deletar histórico: " + e.getMessage());
        }
        return false;
    }

    /**
     * Mapeia um ResultSet para um objeto HistoricoServico
     */
    private HistoricoServico maperarResultSet(ResultSet rs) throws SQLException {
        return new HistoricoServico(
            rs.getInt("id"),
            rs.getInt("id_servico"),
            rs.getTimestamp("data_alteracao").toLocalDateTime(),
            rs.getString("campo_alterado"),
            rs.getString("valor_anterior"),
            rs.getString("valor_novo"),
            rs.getString("tipo_alteracao"),
            rs.getString("observacoes")
        );
    }

    /**
     * Obtém o total de registros de histórico
     */
    public int obterTotal(int idServico) {
        String sql = "SELECT COUNT(*) FROM historico_servicos WHERE id_servico = ?";
        
        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setInt(1, idServico);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter total de históricos: " + e.getMessage());
        }
        return 0;
    }
}