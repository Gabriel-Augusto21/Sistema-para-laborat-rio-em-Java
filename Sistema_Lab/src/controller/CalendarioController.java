package controller;

import dao.CalendarioDAO;
import dao.ServicoDAO;
import dao.ClienteDAO;
import dao.PacienteDAO;
import model.Calendario;
import model.Servico;
import model.Cliente;
import model.Paciente;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CalendarioController {
    private CalendarioDAO calendarioDAO;
    private ServicoDAO servicoDAO;
    private ClienteDAO clienteDAO;
    private PacienteDAO pacienteDAO;

    public CalendarioController() {
        this.calendarioDAO = new CalendarioDAO();
        this.servicoDAO = new ServicoDAO();
        this.clienteDAO = new ClienteDAO();
        this.pacienteDAO = new PacienteDAO();
    }

    public Map<LocalDate, List<Map<String, Object>>> obterAgendaPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        Map<LocalDate, List<Map<String, Object>>> agenda = new HashMap<>();
        
        if (calendarioDAO == null) {
            return agenda;
        }
        
        List<Calendario> calendarios = calendarioDAO.obterPorPeriodo(dataInicio, dataFim);
        
        if (calendarios == null) {
            return agenda;
        }
        
        for (Calendario cal : calendarios) {
            if (cal == null || cal.getIdServico() <= 0) {
                continue;
            }
            
            Servico servico = servicoDAO.obterPorId(cal.getIdServico());
            if (servico != null) {
                Map<String, Object> dados = formatarDadosServico(servico);
                LocalDate data = cal.getDataPrevista();
                agenda.computeIfAbsent(data, k -> new ArrayList<>()).add(dados);
            }
        }
        
        return agenda;
    }

    public List<Map<String, Object>> obterAgendaDoDia(LocalDate data) {
        List<Map<String, Object>> servicos = new ArrayList<>();
        
        if (calendarioDAO == null || data == null) {
            return servicos;
        }
        
        List<Calendario> calendarios = calendarioDAO.obterPorData(data);
        
        if (calendarios == null) {
            return servicos;
        }
        
        for (Calendario cal : calendarios) {
            if (cal == null || cal.getIdServico() <= 0) {
                continue;
            }
            
            Servico servico = servicoDAO.obterPorId(cal.getIdServico());
            if (servico != null) {
                Map<String, Object> dados = formatarDadosServico(servico);
                servicos.add(dados);
            }
        }
        
        return servicos;
    }

    public List<Map<String, Object>> obterProximasEntregas(int dias) {
        List<Map<String, Object>> servicos = new ArrayList<>();
        
        if (calendarioDAO == null) {
            return servicos;
        }
        
        List<Calendario> calendarios = calendarioDAO.obterProximasEntregas(dias);
        
        if (calendarios == null) {
            return servicos;
        }
        
        for (Calendario cal : calendarios) {
            if (cal == null || cal.getIdServico() <= 0) {
                continue;
            }
            
            Servico servico = servicoDAO.obterPorId(cal.getIdServico());
            if (servico != null) {
                Map<String, Object> dados = formatarDadosServico(servico);
                dados.put("data_prevista", cal.getDataPrevista());
                servicos.add(dados);
            }
        }
        
        return servicos;
    }

    public List<Map<String, Object>> obterEntregasAtrasadas() {
        List<Map<String, Object>> servicos = new ArrayList<>();
        
        if (servicoDAO == null) {
            return servicos;
        }
        
        List<Servico> atrasados = servicoDAO.obterAtrasados();
        
        if (atrasados == null) {
            return servicos;
        }
        
        for (Servico servico : atrasados) {
            if (servico == null) {
                continue;
            }
            
            Map<String, Object> dados = formatarDadosServico(servico);
            
            if (servico.getDataPrevistaSaida() != null) {
                long diasAtraso = java.time.temporal.ChronoUnit.DAYS.between(
                    servico.getDataPrevistaSaida(), 
                    LocalDate.now()
                );
                dados.put("dias_atraso", diasAtraso);
            }
            
            servicos.add(dados);
        }
        
        return servicos;
    }

    public Map<String, Object> obterDetalhesServico(int idServico) {
        Map<String, Object> detalhes = new HashMap<>();
        
        if (servicoDAO == null || idServico <= 0) {
            return detalhes;
        }
        
        Servico servico = servicoDAO.obterPorId(idServico);
        if (servico != null) {
            detalhes = formatarDadosServico(servico);
            
            if (clienteDAO != null && servico.getIdDentista() > 0) {
                Cliente dentista = clienteDAO.obterPorId(servico.getIdDentista());
                if (dentista != null) {
                    detalhes.put("dentista_nome", dentista.getNome());
                    detalhes.put("dentista_cro", dentista.getCro());
                } else {
                    detalhes.put("dentista_nome", "N/A");
                    detalhes.put("dentista_cro", "N/A");
                }
            }
            
            if (clienteDAO != null && servico.getIdLaboratorio() > 0) {
                Cliente laboratorio = clienteDAO.obterPorId(servico.getIdLaboratorio());
                if (laboratorio != null) {
                    detalhes.put("laboratorio_nome", laboratorio.getNome());
                } else {
                    detalhes.put("laboratorio_nome", "N/A");
                }
            }
            
            if (pacienteDAO != null && servico.getIdPaciente() > 0) {
                Paciente paciente = pacienteDAO.obterPorId(servico.getIdPaciente());
                if (paciente != null) {
                    detalhes.put("paciente_nome", paciente.getNome());
                    detalhes.put("paciente_cpf", paciente.getCpf());
                } else {
                    detalhes.put("paciente_nome", "N/A");
                    detalhes.put("paciente_cpf", "N/A");
                }
            }
        }
        
        return detalhes;
    }

    public boolean finalizarAgendamento(int idCalendario) {
        if (calendarioDAO == null || idCalendario <= 0) {
            return false;
        }
        return calendarioDAO.atualizarStatus(idCalendario, "Concluido");
    }

    public boolean cancelarAgendamento(int idCalendario) {
        if (calendarioDAO == null || idCalendario <= 0) {
            return false;
        }
        return calendarioDAO.atualizarStatus(idCalendario, "Cancelado");
    }

    public int obterTotalAgendados() {
        List<Map<String, Object>> proximas = obterProximasEntregas(365);
        return proximas != null ? proximas.size() : 0;
    }

    public int obterTotalAtrasados() {
        List<Map<String, Object>> atrasadas = obterEntregasAtrasadas();
        return atrasadas != null ? atrasadas.size() : 0;
    }

    public LocalDate obterProximaEntrega() {
        List<Map<String, Object>> proximas = obterProximasEntregas(30);
        if (proximas != null && !proximas.isEmpty()) {
            Object dataPrevista = proximas.get(0).get("data_prevista");
            if (dataPrevista instanceof LocalDate) {
                return (LocalDate) dataPrevista;
            }
        }
        return null;
    }

    private Map<String, Object> formatarDadosServico(Servico servico) {
        Map<String, Object> dados = new HashMap<>();
        
        if (servico != null) {
            dados.put("id", servico.getId());
            dados.put("tipo_protese", servico.getTipoProtese() != null ? servico.getTipoProtese() : "");
            dados.put("material", servico.getMaterial() != null ? servico.getMaterial() : "");
            dados.put("status", servico.getStatus() != null ? servico.getStatus() : "");
            dados.put("data_entrada", servico.getDataEntrada());
            dados.put("data_prevista_saida", servico.getDataPrevistaSaida());
            dados.put("data_saida", servico.getDataSaida());
            dados.put("valor_servico", servico.getValorServico());
            dados.put("valor_pago", servico.getValorPago());
            dados.put("id_dentista", servico.getIdDentista());
            dados.put("id_laboratorio", servico.getIdLaboratorio());
            dados.put("id_paciente", servico.getIdPaciente());
        }
        
        return dados;
    }
}