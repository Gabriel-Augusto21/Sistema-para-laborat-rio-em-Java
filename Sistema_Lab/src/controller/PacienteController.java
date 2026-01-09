package controller;

import dao.PacienteDAO;
import model.Paciente;
import java.util.List;
import java.util.ArrayList;

/**
 * Controller para Pacientes
 * @author Laboratório de Próteses
 */
public class PacienteController {
    private PacienteDAO pacienteDAO;

    public PacienteController() {
        try {
            this.pacienteDAO = new PacienteDAO();
        } catch (Exception e) {
            System.err.println("Erro ao inicializar PacienteDAO: " + e.getMessage());
            this.pacienteDAO = null;
        }
    }

    public int criarPaciente(Paciente paciente) {
        if (pacienteDAO == null) {
            System.err.println("PacienteDAO não inicializado");
            return -1;
        }
        
        if (paciente == null) {
            System.err.println("Paciente não pode ser nulo");
            return -1;
        }
        
        String erro = validarDadosPaciente(paciente);
        if (erro != null && !erro.isEmpty()) {
            System.err.println("Erro de validação: " + erro);
            return -1;
        }

        try {
            int id = pacienteDAO.criar(paciente);
            if (id > 0) {
                System.out.println("✓ Paciente registrado com sucesso");
            }
            return id;
        } catch (Exception e) {
            System.err.println("Erro ao criar paciente: " + e.getMessage());
            return -1;
        }
    }

    public boolean atualizarPaciente(Paciente paciente) {
        if (pacienteDAO == null) {
            System.err.println("PacienteDAO não inicializado");
            return false;
        }
        
        if (paciente == null) {
            System.err.println("Paciente não pode ser nulo");
            return false;
        }

        try {
            Paciente existente = pacienteDAO.obterPorId(paciente.getId());
            if (existente == null) {
                System.err.println("Paciente não encontrado");
                return false;
            }

            String erro = validarDadosPaciente(paciente);
            if (erro != null && !erro.isEmpty()) {
                System.err.println("Erro de validação: " + erro);
                return false;
            }

            return pacienteDAO.atualizar(paciente);
        } catch (Exception e) {
            System.err.println("Erro ao atualizar paciente: " + e.getMessage());
            return false;
        }
    }

    public List<Paciente> listarTodosPacientes() {
        if (pacienteDAO == null) {
            System.err.println("PacienteDAO não inicializado");
            return new ArrayList<>();
        }
        
        try {
            List<Paciente> pacientes = pacienteDAO.listarTodos();
            return pacientes != null ? pacientes : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao listar pacientes: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Paciente> buscarPacientesPorNome(String nome) {
        if (pacienteDAO == null) {
            System.err.println("PacienteDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (nome == null || nome.trim().isEmpty()) {
            System.err.println("Nome não pode ser vazio");
            return new ArrayList<>();
        }
        
        try {
            List<Paciente> pacientes = pacienteDAO.buscarPorNome(nome);
            return pacientes != null ? pacientes : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao buscar pacientes: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public Paciente obterPaciente(int id) {
        if (pacienteDAO == null) {
            System.err.println("PacienteDAO não inicializado");
            return null;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return null;
        }
        
        try {
            return pacienteDAO.obterPorId(id);
        } catch (Exception e) {
            System.err.println("Erro ao obter paciente: " + e.getMessage());
            return null;
        }
    }

    public int obterTotalPacientes() {
        try {
            List<Paciente> pacientes = listarTodosPacientes();
            return pacientes != null ? pacientes.size() : 0;
        } catch (Exception e) {
            System.err.println("Erro ao contar pacientes: " + e.getMessage());
            return 0;
        }
    }

    public boolean deletarPaciente(int id) {
        if (pacienteDAO == null) {
            System.err.println("PacienteDAO não inicializado");
            return false;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return false;
        }
        
        try {
            return pacienteDAO.deletar(id);
        } catch (Exception e) {
            System.err.println("Erro ao deletar paciente: " + e.getMessage());
            return false;
        }
    }

    private String validarDadosPaciente(Paciente paciente) {
        if (paciente == null) {
            return "Paciente não pode ser nulo";
        }
        
        StringBuilder erros = new StringBuilder();

        if (paciente.getNome() == null || paciente.getNome().trim().isEmpty()) {
            erros.append("Nome obrigatório. ");
        }

        if (paciente.getCpf() == null || paciente.getCpf().trim().isEmpty()) {
            erros.append("CPF obrigatório. ");
        } else if (!validarCPF(paciente.getCpf())) {
            erros.append("CPF inválido. ");
        }

        if (paciente.getTelefone() != null && !paciente.getTelefone().trim().isEmpty()) {
            if (!validarTelefone(paciente.getTelefone())) {
                erros.append("Telefone com formato inválido. ");
            }
        }

        if (paciente.getEmail() != null && !paciente.getEmail().trim().isEmpty()) {
            if (!validarEmail(paciente.getEmail())) {
                erros.append("Email inválido. ");
            }
        }

        return erros.toString();
    }

    private boolean validarCPF(String cpf) {
        if (cpf == null || cpf.isEmpty()) {
            return false;
        }
        return cpf.matches("\\d{11}");
    }

    private boolean validarTelefone(String telefone) {
        if (telefone == null || telefone.isEmpty()) {
            return false;
        }
        return telefone.matches("\\d{10,11}");
    }

    private boolean validarEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
}