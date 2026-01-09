package dao;

import model.Paciente;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para Pacientes
 * @author Laboratório de Próteses
 */
public class PacienteDAO {
    private ConexaoDB conexaoDB;

    public PacienteDAO() {
        this.conexaoDB = ConexaoDB.getInstance();
    }

    public int criar(Paciente paciente) {
        String sql = "INSERT INTO pacientes (nome, cpf, telefone, email, endereco, data_nascimento, observacoes) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setString(1, paciente.getNome());
            stmt.setString(2, paciente.getCpf());
            stmt.setString(3, paciente.getTelefone());
            stmt.setString(4, paciente.getEmail());
            stmt.setString(5, paciente.getEndereco());
            stmt.setObject(6, paciente.getDataNascimento());
            stmt.setString(7, paciente.getObservacoes());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (SQLException e) {
            System.err.println("Erro ao criar paciente: " + e.getMessage());
        }
        return -1;
    }

    public Paciente obterPorId(int id) {
        String sql = "SELECT * FROM pacientes WHERE id = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapearResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar paciente: " + e.getMessage());
        }
        return null;
    }

    public List<Paciente> listarTodos() {
        List<Paciente> pacientes = new ArrayList<>();
        String sql = "SELECT * FROM pacientes ORDER BY nome";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                pacientes.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar pacientes: " + e.getMessage());
        }
        return pacientes;
    }

    public List<Paciente> buscarPorNome(String nome) {
        List<Paciente> pacientes = new ArrayList<>();
        String sql = "SELECT * FROM pacientes WHERE nome ILIKE ? ORDER BY nome";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setString(1, "%" + nome + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                pacientes.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar paciente por nome: " + e.getMessage());
        }
        return pacientes;
    }

    public boolean atualizar(Paciente paciente) {
        String sql = "UPDATE pacientes SET nome = ?, telefone = ?, email = ?, endereco = ?, " +
                     "data_nascimento = ?, observacoes = ? WHERE id = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setString(1, paciente.getNome());
            stmt.setString(2, paciente.getTelefone());
            stmt.setString(3, paciente.getEmail());
            stmt.setString(4, paciente.getEndereco());
            stmt.setObject(5, paciente.getDataNascimento());
            stmt.setString(6, paciente.getObservacoes());
            stmt.setInt(7, paciente.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar paciente: " + e.getMessage());
        }
        return false;
    }

    public boolean deletar(int id) {
        String sql = "DELETE FROM pacientes WHERE id = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao deletar paciente: " + e.getMessage());
        }
        return false;
    }

    private Paciente mapearResultSet(ResultSet rs) throws SQLException {
        Paciente paciente = new Paciente();
        paciente.setId(rs.getInt("id"));
        paciente.setNome(rs.getString("nome"));
        paciente.setCpf(rs.getString("cpf"));
        paciente.setTelefone(rs.getString("telefone"));
        paciente.setEmail(rs.getString("email"));
        paciente.setEndereco(rs.getString("endereco"));
        paciente.setDataNascimento(rs.getObject("data_nascimento", LocalDate.class));
        paciente.setObservacoes(rs.getString("observacoes"));
        paciente.setAtivo(rs.getBoolean("ativo"));
        return paciente;
    }
}