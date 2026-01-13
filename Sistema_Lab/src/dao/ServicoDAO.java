package dao;

import model.Servico;
import java.sql.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


public class ServicoDAO {
    private ConexaoDB conexaoDB;

    public ServicoDAO() {
        this.conexaoDB = ConexaoDB.getInstance();
    }

    public int criar(Servico servico) {
        String sql = "INSERT INTO servicos (id_dentista, id_laboratorio, id_paciente, tipo_protese, " +
                     "material, descricao, data_entrada, data_prevista_saida, status, valor_servico, observacoes_tecnicas) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {

            if (servico.getIdDentista() <= 0)
                stmt.setNull(1, java.sql.Types.INTEGER);
            else
                stmt.setInt(1, servico.getIdDentista());

            if (servico.getIdLaboratorio() <= 0)
                stmt.setNull(2, java.sql.Types.INTEGER);
            else
                stmt.setInt(2, servico.getIdLaboratorio());

            if (servico.getIdPaciente() <= 0)
                stmt.setNull(3, java.sql.Types.INTEGER);
            else
                stmt.setInt(3, servico.getIdPaciente());

            stmt.setString(4, servico.getTipoProtese());
            stmt.setString(5, servico.getMaterial());
            stmt.setString(6, servico.getDescricao());
            stmt.setObject(7, servico.getDataEntrada());
            stmt.setObject(8, servico.getDataPrevistaSaida());
            stmt.setString(9, servico.getStatus());
            stmt.setBigDecimal(10, servico.getValorServico());
            stmt.setString(11, servico.getObservacoesTecnicas());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("id");

        } catch (SQLException e) {
            System.err.println("Erro ao criar serviço: " + e.getMessage());
        }
        return -1;
    }

    public Servico obterPorId(int id) {
        String sql = "SELECT * FROM servicos WHERE id = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapearResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar serviço: " + e.getMessage());
        }
        return null;
    }

    public List<Servico> listarTodos() {
        List<Servico> servicos = new ArrayList<>();
        String sql = "SELECT * FROM servicos ORDER BY data_entrada DESC";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                servicos.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar serviços: " + e.getMessage());
        }
        return servicos;
    }

    public List<Servico> obterPorStatus(String status) {
        List<Servico> servicos = new ArrayList<>();
        String sql = "SELECT * FROM servicos WHERE status = ? ORDER BY data_entrada DESC";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                servicos.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter serviços por status: " + e.getMessage());
        }
        return servicos;
    }

    public List<Servico> obterPorData(LocalDate data) {
        List<Servico> servicos = new ArrayList<>();
        String sql = "SELECT * FROM servicos WHERE DATE(data_entrada) = ? ORDER BY data_entrada";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setObject(1, data);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                servicos.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter serviços por data: " + e.getMessage());
        }
        return servicos;
    }

    public List<Servico> obterPorDentista(int idDentista) {
        List<Servico> servicos = new ArrayList<>();
        String sql = "SELECT * FROM servicos WHERE id_dentista = ? ORDER BY data_entrada DESC";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setInt(1, idDentista);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                servicos.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter serviços por dentista: " + e.getMessage());
        }
        return servicos;
    }

    public List<Servico> obterPorLaboratorio(int idLaboratorio) {
        List<Servico> servicos = new ArrayList<>();
        String sql = "SELECT * FROM servicos WHERE id_laboratorio = ? ORDER BY data_entrada DESC";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setInt(1, idLaboratorio);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                servicos.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter serviços por laboratório: " + e.getMessage());
        }
        return servicos;
    }

    public List<Servico> obterPorPaciente(int idPaciente) {
        List<Servico> servicos = new ArrayList<>();
        String sql = "SELECT * FROM servicos WHERE id_paciente = ? ORDER BY data_entrada DESC";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setInt(1, idPaciente);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                servicos.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter serviços por paciente: " + e.getMessage());
        }
        return servicos;
    }

    public List<Servico> obterAtrasados() {
        List<Servico> servicos = new ArrayList<>();
        String sql = "SELECT * FROM servicos WHERE data_saida IS NULL AND data_prevista_saida < CURRENT_DATE ORDER BY data_prevista_saida";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                servicos.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter serviços atrasados: " + e.getMessage());
        }
        return servicos;
    }

    public List<Servico> obterPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        List<Servico> servicos = new ArrayList<>();
        String sql = "SELECT * FROM servicos WHERE data_entrada BETWEEN ? AND ? ORDER BY data_entrada DESC";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setObject(1, dataInicio);
            stmt.setObject(2, dataFim);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                servicos.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao obter serviços por período: " + e.getMessage());
        }
        return servicos;
    }

    public boolean atualizar(Servico servico) {
        String sql = "UPDATE servicos SET tipo_protese = ?, material = ?, descricao = ?, " +
                     "data_prevista_saida = ?, valor_servico = ?, status = ?, data_saida = ?, " +
                     "valor_pago = ?, observacoes_tecnicas = ? WHERE id = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setString(1, servico.getTipoProtese());
            stmt.setString(2, servico.getMaterial());
            stmt.setString(3, servico.getDescricao());
            stmt.setObject(4, servico.getDataPrevistaSaida());
            stmt.setBigDecimal(5, servico.getValorServico());
            stmt.setString(6, servico.getStatus());
            stmt.setObject(7, servico.getDataSaida());
            stmt.setBigDecimal(8, servico.getValorPago());
            stmt.setString(9, servico.getObservacoesTecnicas());
            stmt.setInt(10, servico.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar serviço: " + e.getMessage());
        }
        return false;
    }

    public boolean registrarPagamento(int id, BigDecimal valor) {
        String sql = "UPDATE servicos SET valor_pago = valor_pago + ? WHERE id = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setBigDecimal(1, valor);
            stmt.setInt(2, id);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao registrar pagamento: " + e.getMessage());
        }
        return false;
    }

    public int contarTodos() {
        String sql = "SELECT COUNT(*) as total FROM servicos";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            System.err.println("Erro ao contar serviços: " + e.getMessage());
        }
        return 0;
    }

    public int contarPorStatus(String status) {
        String sql = "SELECT COUNT(*) as total FROM servicos WHERE status = ?";
        try (PreparedStatement stmt = conexaoDB.getConexao().prepareStatement(sql)) {
            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            System.err.println("Erro ao contar serviços por status: " + e.getMessage());
        }
        return 0;
    }

    private Servico mapearResultSet(ResultSet rs) throws SQLException {
        Servico servico = new Servico();
        servico.setId(rs.getInt("id"));
        servico.setIdDentista(rs.getInt("id_dentista"));
        servico.setIdLaboratorio(rs.getInt("id_laboratorio"));
        servico.setIdPaciente(rs.getInt("id_paciente"));
        servico.setTipoProtese(rs.getString("tipo_protese"));
        servico.setMaterial(rs.getString("material"));
        servico.setDescricao(rs.getString("descricao"));
        servico.setDataEntrada(rs.getObject("data_entrada", LocalDate.class));
        servico.setDataPrevistaSaida(rs.getObject("data_prevista_saida", LocalDate.class));
        servico.setDataSaida(rs.getObject("data_saida", LocalDate.class));
        servico.setStatus(rs.getString("status"));
        servico.setValorServico(rs.getBigDecimal("valor_servico"));
        servico.setValorPago(rs.getBigDecimal("valor_pago"));
        servico.setObservacoesTecnicas(rs.getString("observacoes_tecnicas"));
        return servico;
    }
}