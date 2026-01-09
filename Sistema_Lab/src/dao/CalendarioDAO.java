package dao;

import model.Calendario;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CalendarioDAO {
    private ConexaoDB conexaoDB;

    public CalendarioDAO() {
        this.conexaoDB = ConexaoDB.getInstance();
    }

    public int criar(Calendario calendario) {
        String sql = "INSERT INTO calendario (id_servico, data_prevista, status, notas) " +
                     "VALUES (?, ?, ?, ?) RETURNING id";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setInt(1, calendario.getIdServico());
            stmt.setObject(2, calendario.getDataPrevista());
            stmt.setString(3, calendario.getStatus() != null ? calendario.getStatus() : "Agendado");
            stmt.setString(4, calendario.getNotas());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (SQLException e) {
            System.err.println("Erro ao criar calendário: " + e.getMessage());
        }
        return -1;
    }

    public Calendario obterPorId(int id) {
        String sql = "SELECT * FROM calendario WHERE id = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapearResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar calendário por ID: " + e.getMessage());
        }
        return null;
    }

    public List<Calendario> obterPorData(LocalDate data) {
        List<Calendario> calendarios = new ArrayList<>();
        String sql = "SELECT * FROM calendario WHERE data_prevista = ? ORDER BY id_servico";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setObject(1, data);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                calendarios.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar calendário por data: " + e.getMessage());
        }
        return calendarios;
    }

    public List<Calendario> obterPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        List<Calendario> calendarios = new ArrayList<>();
        String sql = "SELECT * FROM calendario WHERE data_prevista BETWEEN ? AND ? ORDER BY data_prevista";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setObject(1, dataInicio);
            stmt.setObject(2, dataFim);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                calendarios.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar calendário por período: " + e.getMessage());
        }
        return calendarios;
    }

    public List<Calendario> obterProximasEntregas(int dias) {
        List<Calendario> calendarios = new ArrayList<>();
        String sql = "SELECT * FROM calendario WHERE data_prevista BETWEEN CURRENT_DATE AND CURRENT_DATE + INTERVAL '" + dias + " days' " +
                     "AND status = 'Agendado' ORDER BY data_prevista";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                calendarios.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar próximas entregas: " + e.getMessage());
        }
        return calendarios;
    }

    public boolean atualizarStatus(int id, String novoStatus) {
        String sql = "UPDATE calendario SET status = ? WHERE id = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setString(1, novoStatus);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar calendário: " + e.getMessage());
        }
        return false;
    }

    public boolean deletar(int id) {
        String sql = "DELETE FROM calendario WHERE id = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao deletar calendário: " + e.getMessage());
        }
        return false;
    }

    private Calendario mapearResultSet(ResultSet rs) throws SQLException {
        Calendario calendario = new Calendario();
        calendario.setId(rs.getInt("id"));
        calendario.setIdServico(rs.getInt("id_servico"));
        calendario.setDataPrevista(rs.getObject("data_prevista", LocalDate.class));
        calendario.setStatus(rs.getString("status"));
        calendario.setNotas(rs.getString("notas"));
        return calendario;
    }
}