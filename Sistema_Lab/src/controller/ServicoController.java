package controller;

import dao.ServicoDAO;
import dao.CalendarioDAO;
import model.Servico;
import model.Calendario;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;


public class ServicoController {
    private ServicoDAO servicoDAO;
    private CalendarioDAO calendarioDAO;

    public ServicoController() {
        try {
            this.servicoDAO = new ServicoDAO();
            this.calendarioDAO = new CalendarioDAO();
        } catch (Exception e) {
            System.err.println("Erro ao inicializar DAOs: " + e.getMessage());
            this.servicoDAO = null;
            this.calendarioDAO = null;
        }
    }

    public int adicionarServico(int idDentista, int idLaboratorio, int idPaciente, String tipoProtese, 
                                 String material, String descricao, LocalDate dataPrevistaSaida, 
                                 BigDecimal valorServico, String observacoesTecnicas) {
        if (servicoDAO == null) {
            System.err.println("ServicoDAO não inicializado");
            return -1;
        }
        
        if (idDentista <= 0 && idLaboratorio <= 0 && idPaciente <= 0) {
            System.err.println("Pelo menos um deve ser preenchido: Dentista, Laboratório ou Paciente");
            return -1;
        }

        try {
            Servico servico = new Servico();
            servico.setIdDentista(idDentista);
            servico.setIdLaboratorio(idLaboratorio);
            servico.setIdPaciente(idPaciente);
            servico.setTipoProtese(tipoProtese != null ? tipoProtese.trim() : "");
            servico.setMaterial(material != null ? material.trim() : "");
            servico.setDescricao(descricao != null ? descricao.trim() : "");
            servico.setDataEntrada(LocalDate.now());
            servico.setDataPrevistaSaida(dataPrevistaSaida);
            servico.setStatus("Recebido");
            servico.setValorServico(valorServico != null ? valorServico : BigDecimal.ZERO);
            servico.setValorPago(BigDecimal.ZERO);
            servico.setObservacoesTecnicas(observacoesTecnicas != null ? observacoesTecnicas.trim() : "");

            int id = servicoDAO.criar(servico);
            if (id > 0) {
                System.out.println("[OK] Serviço adicionado com sucesso (ID: " + id + ")");
                
                if (calendarioDAO != null && dataPrevistaSaida != null) {
                    Calendario calendario = new Calendario();
                    calendario.setIdServico(id);
                    calendario.setDataPrevista(dataPrevistaSaida);
                    calendario.setStatus("Agendado");
                    calendarioDAO.criar(calendario);
                }
            }
            return id;
        } catch (Exception e) {
            System.err.println("Erro ao adicionar serviço: " + e.getMessage());
            return -1;
        }
    }

    public Servico pesquisarPorId(int id) {
        if (servicoDAO == null) {
            System.err.println("ServicoDAO não inicializado");
            return null;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return null;
        }
        
        try {
            Servico servico = servicoDAO.obterPorId(id);
            if (servico != null) {
                System.out.println("[OK] Serviço encontrado: " + servico.getTipoProtese());
            } else {
                System.err.println("Serviço não encontrado");
            }
            return servico;
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar serviço: " + e.getMessage());
            return null;
        }
    }

    public List<Servico> pesquisarPorStatus(String status) {
        if (servicoDAO == null) {
            System.err.println("ServicoDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (status == null || status.trim().isEmpty()) {
            System.err.println("Status não pode ser vazio");
            return new ArrayList<>();
        }
        
        try {
            List<Servico> servicos = servicoDAO.obterPorStatus(status.trim());
            if (servicos != null && !servicos.isEmpty()) {
                System.out.println("[OK] " + servicos.size() + " serviço(s) encontrado(s)");
            } else {
                System.out.println("Nenhum serviço encontrado com esse status");
            }
            return servicos != null ? servicos : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por status: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Servico> pesquisarPorDentista(int idDentista) {
        if (servicoDAO == null) {
            System.err.println("ServicoDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (idDentista <= 0) {
            System.err.println("ID do dentista inválido");
            return new ArrayList<>();
        }
        
        try {
            List<Servico> servicos = servicoDAO.obterPorDentista(idDentista);
            if (servicos != null && !servicos.isEmpty()) {
                System.out.println("[OK] " + servicos.size() + " serviço(s) encontrado(s)");
            } else {
                System.out.println("Nenhum serviço encontrado para este dentista");
            }
            return servicos != null ? servicos : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por dentista: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Servico> pesquisarPorLaboratorio(int idLaboratorio) {
        if (servicoDAO == null) {
            System.err.println("ServicoDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (idLaboratorio <= 0) {
            System.err.println("ID do laboratório inválido");
            return new ArrayList<>();
        }
        
        try {
            List<Servico> servicos = servicoDAO.obterPorLaboratorio(idLaboratorio);
            if (servicos != null && !servicos.isEmpty()) {
                System.out.println("[OK] " + servicos.size() + " serviço(s) encontrado(s)");
            } else {
                System.out.println("Nenhum serviço encontrado para este laboratório");
            }
            return servicos != null ? servicos : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por laboratório: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Servico> pesquisarPorPaciente(int idPaciente) {
        if (servicoDAO == null) {
            System.err.println("ServicoDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (idPaciente <= 0) {
            System.err.println("ID do paciente inválido");
            return new ArrayList<>();
        }
        
        try {
            List<Servico> servicos = servicoDAO.obterPorPaciente(idPaciente);
            if (servicos != null && !servicos.isEmpty()) {
                System.out.println("[OK] " + servicos.size() + " serviço(s) encontrado(s)");
            } else {
                System.out.println("Nenhum serviço encontrado para este paciente");
            }
            return servicos != null ? servicos : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por paciente: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Servico> pesquisarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (servicoDAO == null) {
            System.err.println("ServicoDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (dataInicio == null || dataFim == null || dataInicio.isAfter(dataFim)) {
            System.err.println("Período inválido");
            return new ArrayList<>();
        }
        
        try {
            List<Servico> servicos = servicoDAO.obterPorPeriodo(dataInicio, dataFim);
            if (servicos != null && !servicos.isEmpty()) {
                System.out.println("[OK] " + servicos.size() + " serviço(s) encontrado(s)");
            } else {
                System.out.println("Nenhum serviço encontrado neste período");
            }
            return servicos != null ? servicos : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por período: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Servico> pesquisarAtrasados() {
        if (servicoDAO == null) {
            System.err.println("ServicoDAO não inicializado");
            return new ArrayList<>();
        }
        
        try {
            List<Servico> servicos = servicoDAO.obterAtrasados();
            if (servicos != null && !servicos.isEmpty()) {
                System.out.println("[OK] " + servicos.size() + " serviço(s) atrasado(s)");
            } else {
                System.out.println("Nenhum serviço atrasado");
            }
            return servicos != null ? servicos : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar atrasados: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Servico> pesquisarPorTipo(String tipoProtese) {
        if (servicoDAO == null) {
            System.err.println("ServicoDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (tipoProtese == null || tipoProtese.trim().isEmpty()) {
            System.err.println("Tipo de prótese não pode ser vazio");
            return new ArrayList<>();
        }
        
        try {
            List<Servico> todos = servicoDAO.listarTodos();
            List<Servico> resultado = todos.stream()
                .filter(s -> s != null && s.getTipoProtese() != null && 
                        s.getTipoProtese().toLowerCase().contains(tipoProtese.trim().toLowerCase()))
                .collect(Collectors.toList());
            
            if (!resultado.isEmpty()) {
                System.out.println("[OK] " + resultado.size() + " serviço(s) encontrado(s)");
            } else {
                System.out.println("Nenhum serviço encontrado com esse tipo");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por tipo: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Servico> listarTodos() {
        if (servicoDAO == null) {
            System.err.println("ServicoDAO não inicializado");
            return new ArrayList<>();
        }
        
        try {
            List<Servico> servicos = servicoDAO.listarTodos();
            if (servicos != null && !servicos.isEmpty()) {
                System.out.println("[OK] Total de " + servicos.size() + " serviço(s)");
            } else {
                System.out.println("Nenhum serviço registrado");
            }
            return servicos != null ? servicos : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao listar serviços: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public boolean editarServico(int id, String tipoProtese, String material, String descricao, 
                                  LocalDate dataPrevistaSaida, BigDecimal valorServico, 
                                  String observacoesTecnicas) {
        if (servicoDAO == null) {
            System.err.println("ServicoDAO não inicializado");
            return false;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return false;
        }

        try {
            Servico servico = servicoDAO.obterPorId(id);
            if (servico == null) {
                System.err.println("Serviço não encontrado");
                return false;
            }

            if (tipoProtese != null && !tipoProtese.trim().isEmpty()) {
                servico.setTipoProtese(tipoProtese.trim());
            }
            if (material != null && !material.trim().isEmpty()) {
                servico.setMaterial(material.trim());
            }
            if (descricao != null && !descricao.trim().isEmpty()) {
                servico.setDescricao(descricao.trim());
            }
            if (dataPrevistaSaida != null) {
                servico.setDataPrevistaSaida(dataPrevistaSaida);
            }
            if (valorServico != null && valorServico.compareTo(BigDecimal.ZERO) > 0) {
                servico.setValorServico(valorServico);
            }
            if (observacoesTecnicas != null && !observacoesTecnicas.trim().isEmpty()) {
                servico.setObservacoesTecnicas(observacoesTecnicas.trim());
            }

            boolean resultado = servicoDAO.atualizar(servico);
            if (resultado) {
                System.out.println("[OK] Serviço editado com sucesso");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao editar serviço: " + e.getMessage());
            return false;
        }
    }

    public boolean atualizarStatus(int id, String novoStatus) {
        if (servicoDAO == null) {
            System.err.println("ServicoDAO não inicializado");
            return false;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return false;
        }

        try {
            Servico servico = servicoDAO.obterPorId(id);
            if (servico == null) {
                System.err.println("Serviço não encontrado");
                return false;
            }

            if (!validarTransicaoStatus(servico.getStatus(), novoStatus)) {
                System.err.println("Transição de status inválida: " + servico.getStatus() + " -> " + novoStatus);
                return false;
            }

            servico.setStatus(novoStatus);
            if (novoStatus.equals("Entregue")) {
                servico.setDataSaida(LocalDate.now());
            }

            boolean resultado = servicoDAO.atualizar(servico);
            if (resultado) {
                System.out.println("[OK] Status atualizado para: " + novoStatus);
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao atualizar status: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarPagamento(int id, BigDecimal valor) {
        if (servicoDAO == null) {
            System.err.println("ServicoDAO não inicializado");
            return false;
        }
        
        if (id <= 0 || valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            System.err.println("ID ou valor inválido");
            return false;
        }

        try {
            boolean resultado = servicoDAO.registrarPagamento(id, valor);
            if (resultado) {
                System.out.println("[OK] Pagamento registrado com sucesso");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao registrar pagamento: " + e.getMessage());
            return false;
        }
    }

    public boolean apagarServico(int id) {
        if (servicoDAO == null) {
            System.err.println("ServicoDAO não inicializado");
            return false;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return false;
        }

        try {
            Servico servico = servicoDAO.obterPorId(id);
            if (servico == null) {
                System.err.println("Serviço não encontrado");
                return false;
            }

            servico.setStatus("Cancelado");
            boolean resultado = servicoDAO.atualizar(servico);
            if (resultado) {
                System.out.println("[OK] Serviço apagado (cancelado) com sucesso");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao apagar serviço: " + e.getMessage());
            return false;
        }
    }

    public int obterTotal() {
        try {
            List<Servico> servicos = listarTodos();
            return servicos.size();
        } catch (Exception e) {
            System.err.println("Erro ao contar serviços: " + e.getMessage());
            return 0;
        }
    }

    public int obterTotalStatus(String status) {
        try {
            List<Servico> servicos = pesquisarPorStatus(status);
            return servicos.size();
        } catch (Exception e) {
            System.err.println("Erro ao contar por status: " + e.getMessage());
            return 0;
        }
    }

    private boolean validarTransicaoStatus(String statusAtual, String novoStatus) {
        if (novoStatus.equals("Cancelado")) {
            return true;
        }
        
        if (statusAtual == null || statusAtual.trim().isEmpty()) {
            return true;
        }
        
        if (statusAtual.equals("Recebido")) {
            return novoStatus.equals("Em producao") || 
                   novoStatus.equals("Finalizado") || 
                   novoStatus.equals("Entregue");
        } 
        else if (statusAtual.equals("Em producao")) {
            return novoStatus.equals("Finalizado") || 
                   novoStatus.equals("Entregue");
        } 
        else if (statusAtual.equals("Finalizado")) {
            return novoStatus.equals("Entregue");
        } 
        else if (statusAtual.equals("Entregue")) {
            return false;
        }
        else if (statusAtual.equals("Cancelado")) {
            return false;
        }
        
        return false;
    }
}