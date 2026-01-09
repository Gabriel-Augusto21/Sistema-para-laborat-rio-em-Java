package controller;

import dao.ServicoDAO;
import dao.CalendarioDAO;
import model.Servico;
import model.Calendario;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

/**
 * Controller para Serviços (Entrada/Saída)
 * @author Laboratório de Próteses
 */
public class ServicoController {
    private ServicoDAO servicoDAO;
    private CalendarioDAO calendarioDAO;

    public ServicoController() {
        this.servicoDAO = new ServicoDAO();
        this.calendarioDAO = new CalendarioDAO();
    }

    public int registrarServico(Servico servico) {
        String erro = validarServico(servico);
        if (!erro.isEmpty()) {
            System.err.println("Erro de validação: " + erro);
            return -1;
        }

        int idServico = servicoDAO.criar(servico);
        
        if (idServico > 0) {
            Calendario cal = new Calendario(idServico, servico.getDataPrevistaSaida());
            calendarioDAO.criar(cal);
            System.out.println("✓ Serviço registrado com sucesso");
        }
        
        return idServico;
    }

    public boolean atualizarStatus(int idServico, String novoStatus) {
        List<String> statusValidos = List.of("Recebido", "Em producao", "Finalizado", "Entregue");
        
        if (!statusValidos.contains(novoStatus)) {
            System.err.println("Status inválido: " + novoStatus);
            return false;
        }

        Servico servico = servicoDAO.obterPorId(idServico);
        if (servico == null) {
            System.err.println("Serviço não encontrado");
            return false;
        }

        if ("Entregue".equals(servico.getStatus())) {
            System.err.println("Não é possível alterar serviço já entregue");
            return false;
        }

        servico.setStatus(novoStatus);
        
        if ("Entregue".equals(novoStatus)) {
            servico.setDataSaida(LocalDate.now());
        }

        return servicoDAO.atualizar(servico);
    }

    public List<Servico> listarTodosServicos() {
        return servicoDAO.listarTodos();
    }

    public List<Servico> listarServicoEmAndamento() {
        return servicoDAO.obterPorStatus("Em producao");
    }

    public List<Servico> listarServicosAtrasados() {
        return servicoDAO.obterAtrasados();
    }

    public List<Servico> obterServicosPorData(LocalDate data) {
        return servicoDAO.obterPorData(data);
    }

    public List<Servico> obterServicosPorDentista(int idDentista) {
        return servicoDAO.obterPorDentista(idDentista);
    }

    public List<Servico> obterServicosPorLaboratorio(int idLaboratorio) {
        return servicoDAO.obterPorLaboratorio(idLaboratorio);
    }

    public List<Servico> obterServicosPorPaciente(int idPaciente) {
        return servicoDAO.obterPorPaciente(idPaciente);
    }

    public List<Servico> obterServicosPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        return servicoDAO.obterPorPeriodo(dataInicio, dataFim);
    }

    public Servico obterServico(int id) {
        return servicoDAO.obterPorId(id);
    }

    public int obterTotalServicos() {
        return servicoDAO.contarTodos();
    }

    public int obterTotalServicosStatus(String status) {
        return servicoDAO.contarPorStatus(status);
    }

    public boolean registrarPagamento(int idServico, BigDecimal valor) {
        return servicoDAO.registrarPagamento(idServico, valor);
    }

    public long calcularDiasAtraso(int idServico) {
        Servico servico = servicoDAO.obterPorId(idServico);
        if (servico != null && servico.getDataSaida() == null && 
            servico.getDataPrevistaSaida().isBefore(LocalDate.now())) {
            return java.time.temporal.ChronoUnit.DAYS.between(
                servico.getDataPrevistaSaida(), 
                LocalDate.now()
            );
        }
        return 0;
    }

    private String validarServico(Servico servico) {
        StringBuilder erros = new StringBuilder();

        if (servico.getIdDentista() <= 0) {
            erros.append("Dentista inválido. ");
        }
        
        if (servico.getIdLaboratorio() <= 0) {
            erros.append("Laboratório inválido. ");
        }
        
        if (servico.getIdPaciente() <= 0) {
            erros.append("Paciente inválido. ");
        }

        if (servico.getTipoProtese() == null || servico.getTipoProtese().trim().isEmpty()) {
            erros.append("Tipo de prótese obrigatório. ");
        }

        if (servico.getDataEntrada() == null) {
            erros.append("Data de entrada obrigatória. ");
        }

        if (servico.getDataPrevistaSaida() == null) {
            erros.append("Data prevista de saída obrigatória. ");
        }

        if (servico.getDataPrevistaSaida() != null && servico.getDataEntrada() != null &&
            servico.getDataPrevistaSaida().isBefore(servico.getDataEntrada())) {
            erros.append("Data de saída não pode ser antes da entrada. ");
        }

        if (servico.getValorServico() == null || servico.getValorServico().compareTo(BigDecimal.ZERO) <= 0) {
            erros.append("Valor de serviço inválido. ");
        }

        return erros.toString();
    }
}