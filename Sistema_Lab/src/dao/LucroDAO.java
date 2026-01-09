package dao;

import model.Lucro;
import java.sql.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para Lucros/Faturamento
 * @author Laboratório de Próteses
 */
public class LucroDAO {
    private ConexaoDB conexaoDB;

    public LucroDAO() {
        this.conexaoDB = ConexaoDB.getInstance();
    }

    public int criar(Lucro lucro) {
        String sql = "INSERT INTO lucros (id_servico, tipo_origem, id_cliente, valor, data_lancamento, mes_referencia, observacoes) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setInt(1, lucro.getIdServico());
            stmt.setString(2, lucro.getTipoOrigem());
            stmt.setInt(3, lucro.getIdCliente());
            stmt.setBigDecimal(4, lucro.getValor());
            stmt.setObject(5, lucro.getDataLancamento());
            stmt.setString(6, lucro.getMesReferencia());
            stmt.setString(7, lucro.getObservacoes());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (SQLException e) {
            System.err.println("Erro ao criar lucro: " + e.getMessage());
        }
        return -1;
    }

    public BigDecimal obterLucroTotal() {
        String sql = "SELECT SUM(valor) as total FROM lucros";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getBigDecimal("total");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter lucro total: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    public BigDecimal obterLucroPorDia(LocalDate data) {
        String sql = "SELECT SUM(valor) as total FROM lucros WHERE DATE(data_lancamento) = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setObject(1, data);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal("total");
                return total != null ? total : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter lucro do dia: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    public BigDecimal obterLucroPorMes(String mes) {
        String sql = "SELECT SUM(valor) as total FROM lucros WHERE mes_referencia = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setString(1, mes);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal("total");
                return total != null ? total : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter lucro do mês: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    public BigDecimal obterLucroPorCliente(int idCliente) {
        String sql = "SELECT SUM(valor) as total FROM lucros WHERE id_cliente = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal("total");
                return total != null ? total : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter lucro por cliente: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    public BigDecimal obterLucroPorClienteMes(int idCliente, String mes) {
        String sql = "SELECT SUM(valor) as total FROM lucros WHERE id_cliente = ? AND mes_referencia = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            stmt.setString(2, mes);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal("total");
                return total != null ? total : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter lucro por cliente/mês: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    public List<Lucro> listarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        List<Lucro> lucros = new ArrayList<>();
        String sql = "SELECT * FROM lucros WHERE data_lancamento BETWEEN ? AND ? ORDER BY data_lancamento DESC";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setObject(1, dataInicio);
            stmt.setObject(2, dataFim);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                lucros.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar lucros por período: " + e.getMessage());
        }
        return lucros;
    }

    public boolean deletar(int id) {
        String sql = "DELETE FROM lucros WHERE id = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao deletar lucro: " + e.getMessage());
        }
        return false;
    }

    private Lucro mapearResultSet(ResultSet rs) throws SQLException {
        Lucro lucro = new Lucro();
        lucro.setId(rs.getInt("id"));
        lucro.setIdServico(rs.getInt("id_servico"));
        lucro.setTipoOrigem(rs.getString("tipo_origem"));
        lucro.setIdCliente(rs.getInt("id_cliente"));
        lucro.setValor(rs.getBigDecimal("valor"));
        lucro.setDataLancamento(rs.getObject("data_lancamento", LocalDate.class));
        lucro.setMesReferencia(rs.getString("mes_referencia"));
        lucro.setObservacoes(rs.getString("observacoes"));
        return lucro;
    }
}