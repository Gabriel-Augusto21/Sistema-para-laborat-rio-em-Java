package controller;

import dao.PacienteDAO;
import model.Paciente;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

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

    public int adicionarPaciente(String nome, String cpf, String telefone, String email, String endereco, LocalDate dataNascimento, String observacoes) {
        if (pacienteDAO == null) {
            System.err.println("PacienteDAO não inicializado");
            return -1;
        }

        try {
            Paciente paciente = new Paciente();
            paciente.setNome(nome != null ? nome.trim() : "");
            paciente.setCpf(cpf != null ? cpf.trim() : "");
            paciente.setTelefone(telefone != null ? telefone.trim() : "");
            paciente.setEmail(email != null ? email.trim() : "");
            paciente.setEndereco(endereco != null ? endereco.trim() : "");
            paciente.setDataNascimento(dataNascimento);
            paciente.setObservacoes(observacoes != null ? observacoes.trim() : "");
            paciente.setAtivo(true);

            int id = pacienteDAO.criar(paciente);
            if (id > 0) {
                System.out.println("[OK] Paciente adicionado com sucesso (ID: " + id + ")");
            }
            return id;
        } catch (Exception e) {
            System.err.println("Erro ao adicionar paciente: " + e.getMessage());
            return -1;
        }
    }

    public Paciente pesquisarPorId(int id) {
        if (pacienteDAO == null) {
            System.err.println("PacienteDAO não inicializado");
            return null;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return null;
        }
        
        try {
            Paciente paciente = pacienteDAO.obterPorId(id);
            if (paciente != null) {
                System.out.println("[OK] Paciente encontrado: " + paciente.getNome());
            } else {
                System.err.println("Paciente não encontrado");
            }
            return paciente;
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar paciente: " + e.getMessage());
            return null;
        }
    }

    public List<Paciente> pesquisarPorNome(String nome) {
        if (pacienteDAO == null) {
            System.err.println("PacienteDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (nome == null || nome.trim().isEmpty()) {
            System.err.println("Nome não pode ser vazio");
            return new ArrayList<>();
        }
        
        try {
            List<Paciente> pacientes = pacienteDAO.buscarPorNome(nome.trim());
            if (pacientes != null && !pacientes.isEmpty()) {
                System.out.println("[OK] " + pacientes.size() + " paciente(s) encontrado(s)");
            } else {
                System.out.println("Nenhum paciente encontrado com esse nome");
            }
            return pacientes != null ? pacientes : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por nome: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public Paciente pesquisarPorCpf(String cpf) {
        if (pacienteDAO == null) {
            System.err.println("PacienteDAO não inicializado");
            return null;
        }
        
        if (cpf == null || cpf.trim().isEmpty()) {
            System.err.println("CPF não pode ser vazio");
            return null;
        }
        
        try {
            List<Paciente> todos = pacienteDAO.listarTodos();
            Paciente resultado = todos.stream()
                .filter(p -> p != null && p.getCpf().equals(cpf.trim()))
                .findFirst()
                .orElse(null);
            
            if (resultado != null) {
                System.out.println("[OK] Paciente encontrado: " + resultado.getNome());
            } else {
                System.out.println("Nenhum paciente encontrado com esse CPF");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por CPF: " + e.getMessage());
            return null;
        }
    }

    public List<Paciente> pesquisarPorEmail(String email) {
        if (pacienteDAO == null) {
            System.err.println("PacienteDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (email == null || email.trim().isEmpty()) {
            System.err.println("Email não pode ser vazio");
            return new ArrayList<>();
        }
        
        try {
            List<Paciente> todos = pacienteDAO.listarTodos();
            List<Paciente> resultado = todos.stream()
                .filter(p -> p != null && p.getEmail() != null && p.getEmail().contains(email.trim()))
                .collect(Collectors.toList());
            
            if (!resultado.isEmpty()) {
                System.out.println("[OK] " + resultado.size() + " paciente(s) encontrado(s)");
            } else {
                System.out.println("Nenhum paciente encontrado com esse email");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por email: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Paciente> pesquisarPorTelefone(String telefone) {
        if (pacienteDAO == null) {
            System.err.println("PacienteDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (telefone == null || telefone.trim().isEmpty()) {
            System.err.println("Telefone não pode ser vazio");
            return new ArrayList<>();
        }
        
        try {
            List<Paciente> todos = pacienteDAO.listarTodos();
            List<Paciente> resultado = todos.stream()
                .filter(p -> p != null && p.getTelefone() != null && p.getTelefone().contains(telefone.trim()))
                .collect(Collectors.toList());
            
            if (!resultado.isEmpty()) {
                System.out.println("[OK] " + resultado.size() + " paciente(s) encontrado(s)");
            } else {
                System.out.println("Nenhum paciente encontrado com esse telefone");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por telefone: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Paciente> listarTodos() {
        if (pacienteDAO == null) {
            System.err.println("PacienteDAO não inicializado");
            return new ArrayList<>();
        }
        
        try {
            List<Paciente> pacientes = pacienteDAO.listarTodos();
            if (pacientes != null && !pacientes.isEmpty()) {
                System.out.println("[OK] Total de " + pacientes.size() + " paciente(s)");
            } else {
                System.out.println("Nenhum paciente registrado");
            }
            return pacientes != null ? pacientes : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao listar pacientes: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public boolean editarPaciente(int id, String nome, String cpf, String telefone, String email, String endereco, LocalDate dataNascimento, String observacoes) {
        if (pacienteDAO == null) {
            System.err.println("PacienteDAO não inicializado");
            return false;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return false;
        }

        try {
            Paciente paciente = pacienteDAO.obterPorId(id);
            if (paciente == null) {
                System.err.println("Paciente não encontrado");
                return false;
            }

            if (nome != null && !nome.trim().isEmpty()) {
                paciente.setNome(nome.trim());
            }
            if (cpf != null && !cpf.trim().isEmpty()) {
                paciente.setCpf(cpf.trim());
            }
            if (telefone != null && !telefone.trim().isEmpty()) {
                paciente.setTelefone(telefone.trim());
            }
            if (email != null && !email.trim().isEmpty()) {
                paciente.setEmail(email.trim());
            }
            if (endereco != null && !endereco.trim().isEmpty()) {
                paciente.setEndereco(endereco.trim());
            }
            if (dataNascimento != null) {
                paciente.setDataNascimento(dataNascimento);
            }
            if (observacoes != null && !observacoes.trim().isEmpty()) {
                paciente.setObservacoes(observacoes.trim());
            }

            boolean resultado = pacienteDAO.atualizar(paciente);
            if (resultado) {
                System.out.println("[OK] Paciente editado com sucesso");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao editar paciente: " + e.getMessage());
            return false;
        }
    }

    public boolean apagarPaciente(int id) {
        if (pacienteDAO == null) {
            System.err.println("PacienteDAO não inicializado");
            return false;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return false;
        }

        try {
            Paciente paciente = pacienteDAO.obterPorId(id);
            if (paciente == null) {
                System.err.println("Paciente não encontrado");
                return false;
            }

            boolean resultado = pacienteDAO.deletar(id);
            if (resultado) {
                System.out.println("[OK] Paciente apagado com sucesso");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao apagar paciente: " + e.getMessage());
            return false;
        }
    }

    public int obterTotal() {
        try {
            List<Paciente> pacientes = listarTodos();
            return pacientes.size();
        } catch (Exception e) {
            System.err.println("Erro ao contar pacientes: " + e.getMessage());
            return 0;
        }
    }
}