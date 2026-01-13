package controller;

import dao.CalendarioDAO;
import dao.ServicoDAO;
import model.Calendario;
import model.Servico;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller para Calendário - CRUD COMPLETO
 * @author Laboratório de Próteses
 */
public class CalendarioController {
    private CalendarioDAO calendarioDAO;
    private ServicoDAO servicoDAO;

    public CalendarioController() {
        try {
            this.calendarioDAO = new CalendarioDAO();
            this.servicoDAO = new ServicoDAO();
        } catch (Exception e) {
            System.err.println("Erro ao inicializar DAOs: " + e.getMessage());
            this.calendarioDAO = null;
        }
    }

    // ==================== CREATE - ADICIONAR ====================
    public int adicionarAgendamento(int idServico, LocalDate dataPrevista, String observacoes) {
        if (calendarioDAO == null) {
            System.err.println("CalendarioDAO não inicializado");
            return -1;
        }
        
        if (idServico <= 0) {
            System.err.println("ID do serviço é obrigatório");
            return -1;
        }
        
        if (dataPrevista == null) {
            System.err.println("Data prevista é obrigatória");
            return -1;
        }

        try {
            Calendario calendario = new Calendario();
            calendario.setIdServico(idServico);
            calendario.setDataPrevista(dataPrevista);
            calendario.setStatus("Agendado");
            calendario.setNotas(observacoes != null ? observacoes.trim() : null);

            int id = calendarioDAO.criar(calendario);
            if (id > 0) {
                System.out.println("✓ Agendamento adicionado com sucesso (ID: " + id + ")");
            }
            return id;
        } catch (Exception e) {
            System.err.println("Erro ao adicionar agendamento: " + e.getMessage());
            return -1;
        }
    }

    // ==================== READ - PESQUISAR ====================
    public Calendario pesquisarPorId(int id) {
        if (calendarioDAO == null) {
            System.err.println("CalendarioDAO não inicializado");
            return null;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return null;
        }
        
        try {
            Calendario calendario = calendarioDAO.obterPorId(id);
            if (calendario != null) {
                System.out.println("✓ Agendamento encontrado");
            } else {
                System.err.println("Agendamento não encontrado");
            }
            return calendario;
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar agendamento: " + e.getMessage());
            return null;
        }
    }

    public List<Calendario> pesquisarPorData(LocalDate data) {
        if (calendarioDAO == null) {
            System.err.println("CalendarioDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (data == null) {
            System.err.println("Data não pode ser nula");
            return new ArrayList<>();
        }
        
        try {
            List<Calendario> calendarios = calendarioDAO.obterPorData(data);
            if (calendarios != null && !calendarios.isEmpty()) {
                System.out.println("✓ " + calendarios.size() + " agendamento(s) encontrado(s)");
            } else {
                System.out.println("Nenhum agendamento encontrado para esta data");
            }
            return calendarios != null ? calendarios : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por data: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Calendario> pesquisarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (calendarioDAO == null) {
            System.err.println("CalendarioDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (dataInicio == null || dataFim == null || dataInicio.isAfter(dataFim)) {
            System.err.println("Período inválido");
            return new ArrayList<>();
        }
        
        try {
            List<Calendario> calendarios = calendarioDAO.obterPorPeriodo(dataInicio, dataFim);
            if (calendarios != null && !calendarios.isEmpty()) {
                System.out.println("✓ " + calendarios.size() + " agendamento(s) encontrado(s)");
            } else {
                System.out.println("Nenhum agendamento encontrado neste período");
            }
            return calendarios != null ? calendarios : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por período: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Calendario> pesquisarProximas(int dias) {
        if (calendarioDAO == null) {
            System.err.println("CalendarioDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (dias <= 0) {
            dias = 30;
        }
        
        try {
            List<Calendario> calendarios = calendarioDAO.obterProximasEntregas(dias);
            if (calendarios != null && !calendarios.isEmpty()) {
                System.out.println("✓ " + calendarios.size() + " próxima(s) entrega(s)");
            } else {
                System.out.println("Nenhuma próxima entrega");
            }
            return calendarios != null ? calendarios : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar próximas: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Calendario> pesquisarPorStatus(String status) {
        if (calendarioDAO == null) {
            System.err.println("CalendarioDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (status == null || status.trim().isEmpty()) {
            System.err.println("Status não pode ser vazio");
            return new ArrayList<>();
        }
        
        try {
            List<Calendario> todos = calendarioDAO.obterPorPeriodo(LocalDate.now().minusYears(1), LocalDate.now().plusYears(1));
            List<Calendario> resultado = todos.stream()
                .filter(c -> c != null && c.getStatus() != null && c.getStatus().equals(status.trim()))
                .collect(Collectors.toList());
            
            if (!resultado.isEmpty()) {
                System.out.println("✓ " + resultado.size() + " agendamento(s) encontrado(s)");
            } else {
                System.out.println("Nenhum agendamento encontrado com esse status");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por status: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Calendario> listarTodos() {
        if (calendarioDAO == null) {
            System.err.println("CalendarioDAO não inicializado");
            return new ArrayList<>();
        }
        
        try {
            List<Calendario> calendarios = calendarioDAO.obterPorPeriodo(LocalDate.now().minusYears(5), LocalDate.now().plusYears(5));
            if (calendarios != null && !calendarios.isEmpty()) {
                System.out.println("✓ Total de " + calendarios.size() + " agendamento(s)");
            } else {
                System.out.println("Nenhum agendamento registrado");
            }
            return calendarios != null ? calendarios : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao listar agendamentos: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // ==================== UPDATE - EDITAR ====================
    public boolean editarAgendamento(int id, LocalDate dataPrevista, String status, String observacoes) {
        if (calendarioDAO == null) {
            System.err.println("CalendarioDAO não inicializado");
            return false;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return false;
        }

        try {
            Calendario calendario = calendarioDAO.obterPorId(id);
            if (calendario == null) {
                System.err.println("Agendamento não encontrado");
                return false;
            }

            // Atualiza status se fornecido
            if (status != null && !status.trim().isEmpty()) {
                boolean resultado = calendarioDAO.atualizarStatus(id, status.trim());
                if (resultado) {
                    System.out.println("✓ Agendamento editado com sucesso");
                }
                return resultado;
            }

            System.out.println("✓ Agendamento editado com sucesso");
            return true;
        } catch (Exception e) {
            System.err.println("Erro ao editar agendamento: " + e.getMessage());
            return false;
        }
    }

    public boolean atualizarStatus(int id, String novoStatus) {
        if (calendarioDAO == null || id <= 0) {
            return false;
        }

        try {
            boolean resultado = calendarioDAO.atualizarStatus(id, novoStatus != null ? novoStatus : "Concluido");
            if (resultado) {
                System.out.println("✓ Status atualizado");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao atualizar status: " + e.getMessage());
            return false;
        }
    }

    // ==================== DELETE - APAGAR ====================
    public boolean apagarAgendamento(int id) {
        if (calendarioDAO == null) {
            System.err.println("CalendarioDAO não inicializado");
            return false;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return false;
        }

        try {
            Calendario calendario = calendarioDAO.obterPorId(id);
            if (calendario == null) {
                System.err.println("Agendamento não encontrado");
                return false;
            }

            boolean resultado = calendarioDAO.deletar(id);
            if (resultado) {
                System.out.println("✓ Agendamento apagado com sucesso");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao apagar agendamento: " + e.getMessage());
            return false;
        }
    }

    // ==================== CONTAGEM ====================
    public int obterTotal() {
        try {
            List<Calendario> calendarios = listarTodos();
            return calendarios.size();
        } catch (Exception e) {
            System.err.println("Erro ao contar agendamentos: " + e.getMessage());
            return 0;
        }
    }

    public int obterTotalAtrasados() {
        try {
            if (servicoDAO != null) {
                List<Servico> atrasados = servicoDAO.obterAtrasados();
                return atrasados != null ? atrasados.size() : 0;
            }
        } catch (Exception e) {
            System.err.println("Erro ao contar atrasados: " + e.getMessage());
        }
        return 0;
    }

    // ==================== INFORMAÇÕES ====================
    public Map<String, Object> obterDetalhesAgendamento(int id) {
        Map<String, Object> detalhes = new HashMap<>();
        
        if (calendarioDAO == null || servicoDAO == null || id <= 0) {
            return detalhes;
        }
        
        try {
            Calendario calendario = calendarioDAO.obterPorId(id);
            if (calendario != null && calendario.getIdServico() > 0) {
                Servico servico = servicoDAO.obterPorId(calendario.getIdServico());
                if (servico != null) {
                    detalhes.put("id_agendamento", id);
                    detalhes.put("id_servico", servico.getId());
                    detalhes.put("tipo_protese", servico.getTipoProtese());
                    detalhes.put("data_entrada", servico.getDataEntrada());
                    detalhes.put("data_prevista_saida", servico.getDataPrevistaSaida());
                    detalhes.put("status", calendario.getStatus());
                    detalhes.put("valor", servico.getValorServico());
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao obter detalhes: " + e.getMessage());
        }
        
        return detalhes;
    }
}