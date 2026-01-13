package controller;

import dao.ClienteDAO;
import model.Cliente;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class ClienteController {
    private ClienteDAO clienteDAO;

    public ClienteController() {
        try {
            this.clienteDAO = new ClienteDAO();
        } catch (Exception e) {
            System.err.println("Erro ao inicializar ClienteDAO: " + e.getMessage());
            this.clienteDAO = null;
        }
    }

    public int adicionarCliente(String nome, String tipo, String cro, String telefone, String email, String endereco, String observacoes) {
        if (clienteDAO == null) {
            System.err.println("ClienteDAO não inicializado");
            return -1;
        }

        try {
            Cliente cliente = new Cliente();
            cliente.setNome(nome != null ? nome.trim() : "");
            cliente.setTipo(tipo != null ? tipo.trim().toLowerCase() : "");
            cliente.setCro(cro != null ? cro.trim() : "");
            cliente.setTelefone(telefone != null ? telefone.trim() : "");
            cliente.setEmail(email != null ? email.trim() : "");
            cliente.setEndereco(endereco != null ? endereco.trim() : "");
            cliente.setObservacoes(observacoes != null ? observacoes.trim() : "");
            cliente.setAtivo(true);

            int id = clienteDAO.criar(cliente);
            if (id > 0) {
                System.out.println("[OK] Cliente adicionado com sucesso (ID: " + id + ")");
            }
            return id;
        } catch (Exception e) {
            System.err.println("Erro ao adicionar cliente: " + e.getMessage());
            return -1;
        }
    }

    public Cliente pesquisarPorId(int id) {
        if (clienteDAO == null) {
            System.err.println("ClienteDAO não inicializado");
            return null;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return null;
        }
        
        try {
            Cliente cliente = clienteDAO.obterPorId(id);
            if (cliente != null) {
                System.out.println("[OK] Cliente encontrado: " + cliente.getNome());
            } else {
                System.err.println("Cliente não encontrado");
            }
            return cliente;
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar cliente: " + e.getMessage());
            return null;
        }
    }

    public Cliente pesquisarPorCro(String cro) {
        if (clienteDAO == null) {
            System.err.println("ClienteDAO não inicializado");
            return null;
        }
        
        if (cro == null || cro.trim().isEmpty()) {
            System.err.println("CRO/CNPJ não pode ser vazio");
            return null;
        }
        
        try {
            Cliente cliente = clienteDAO.obterPorCro(cro.trim());
            if (cliente != null) {
                System.out.println("[OK] Cliente encontrado: " + cliente.getNome());
            } else {
                System.err.println("Cliente não encontrado");
            }
            return cliente;
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por CRO: " + e.getMessage());
            return null;
        }
    }

    public List<Cliente> pesquisarPorNome(String nome) {
        if (clienteDAO == null) {
            System.err.println("ClienteDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (nome == null || nome.trim().isEmpty()) {
            System.err.println("Nome não pode ser vazio");
            return new ArrayList<>();
        }
        
        try {
            List<Cliente> clientes = clienteDAO.buscarPorNome(nome.trim());
            if (clientes != null && !clientes.isEmpty()) {
                System.out.println("[OK] " + clientes.size() + " cliente(s) encontrado(s)");
            } else {
                System.out.println("Nenhum cliente encontrado com esse nome");
            }
            return clientes != null ? clientes : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por nome: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Cliente> pesquisarPorTipo(String tipo) {
        if (clienteDAO == null) {
            System.err.println("ClienteDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (tipo == null || tipo.trim().isEmpty()) {
            System.err.println("Tipo não pode ser vazio");
            return new ArrayList<>();
        }
        
        try {
            List<Cliente> clientes = clienteDAO.listarPorTipo(tipo.trim().toLowerCase());
            if (clientes != null && !clientes.isEmpty()) {
                System.out.println("[OK] " + clientes.size() + " cliente(s) do tipo '" + tipo + "' encontrado(s)");
            } else {
                System.out.println("Nenhum cliente do tipo '" + tipo + "' encontrado");
            }
            return clientes != null ? clientes : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por tipo: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Cliente> pesquisarPorEmail(String email) {
        if (clienteDAO == null) {
            System.err.println("ClienteDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (email == null || email.trim().isEmpty()) {
            System.err.println("Email não pode ser vazio");
            return new ArrayList<>();
        }
        
        try {
            List<Cliente> todos = clienteDAO.listarTodos();
            List<Cliente> resultado = todos.stream()
                .filter(c -> c != null && c.getEmail() != null && c.getEmail().contains(email.trim()))
                .collect(Collectors.toList());
            
            if (!resultado.isEmpty()) {
                System.out.println("[OK] " + resultado.size() + " cliente(s) encontrado(s)");
            } else {
                System.out.println("Nenhum cliente encontrado com esse email");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por email: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Cliente> pesquisarPorTelefone(String telefone) {
        if (clienteDAO == null) {
            System.err.println("ClienteDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (telefone == null || telefone.trim().isEmpty()) {
            System.err.println("Telefone não pode ser vazio");
            return new ArrayList<>();
        }
        
        try {
            List<Cliente> todos = clienteDAO.listarTodos();
            List<Cliente> resultado = todos.stream()
                .filter(c -> c != null && c.getTelefone() != null && c.getTelefone().contains(telefone.trim()))
                .collect(Collectors.toList());
            
            if (!resultado.isEmpty()) {
                System.out.println("[OK] " + resultado.size() + " cliente(s) encontrado(s)");
            } else {
                System.out.println("Nenhum cliente encontrado com esse telefone");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por telefone: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Cliente> listarTodos() {
        if (clienteDAO == null) {
            System.err.println("ClienteDAO não inicializado");
            return new ArrayList<>();
        }
        
        try {
            List<Cliente> clientes = clienteDAO.listarTodos();
            if (clientes != null && !clientes.isEmpty()) {
                System.out.println("[OK] Total de " + clientes.size() + " cliente(s)");
            } else {
                System.out.println("Nenhum cliente registrado");
            }
            return clientes != null ? clientes : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao listar clientes: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Cliente> listarDentistas() {
        return pesquisarPorTipo("dentista");
    }

    public List<Cliente> listarLaboratorios() {
        return pesquisarPorTipo("laboratorio");
    }

    public boolean editarCliente(int id, String nome, String tipo, String cro, String telefone, String email, String endereco, String observacoes) {
        if (clienteDAO == null) {
            System.err.println("ClienteDAO não inicializado");
            return false;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return false;
        }

        try {
            Cliente cliente = clienteDAO.obterPorId(id);
            if (cliente == null) {
                System.err.println("Cliente não encontrado");
                return false;
            }

            if (nome != null && !nome.trim().isEmpty()) {
                cliente.setNome(nome.trim());
            }
            if (tipo != null && !tipo.trim().isEmpty()) {
                cliente.setTipo(tipo.trim().toLowerCase());
            }
            if (cro != null && !cro.trim().isEmpty()) {
                cliente.setCro(cro.trim());
            }
            if (telefone != null && !telefone.trim().isEmpty()) {
                cliente.setTelefone(telefone.trim());
            }
            if (email != null && !email.trim().isEmpty()) {
                cliente.setEmail(email.trim());
            }
            if (endereco != null && !endereco.trim().isEmpty()) {
                cliente.setEndereco(endereco.trim());
            }
            if (observacoes != null && !observacoes.trim().isEmpty()) {
                cliente.setObservacoes(observacoes.trim());
            }

            boolean resultado = clienteDAO.atualizar(cliente);
            if (resultado) {
                System.out.println("[OK] Cliente editado com sucesso");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao editar cliente: " + e.getMessage());
            return false;
        }
    }

    public boolean ativarCliente(int id) {
        if (clienteDAO == null || id <= 0) {
            return false;
        }
        
        try {
            boolean resultado = clienteDAO.ativar(id);
            if (resultado) {
                System.out.println("[OK] Cliente ativado");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao ativar cliente: " + e.getMessage());
            return false;
        }
    }

    public boolean desativarCliente(int id) {
        if (clienteDAO == null || id <= 0) {
            return false;
        }
        
        try {
            boolean resultado = clienteDAO.desativar(id);
            if (resultado) {
                System.out.println("[OK] Cliente desativado");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao desativar cliente: " + e.getMessage());
            return false;
        }
    }

    public boolean apagarCliente(int id) {
        if (clienteDAO == null) {
            System.err.println("ClienteDAO não inicializado");
            return false;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return false;
        }

        try {
            Cliente cliente = clienteDAO.obterPorId(id);
            if (cliente == null) {
                System.err.println("Cliente não encontrado");
                return false;
            }

            boolean resultado = clienteDAO.desativar(id);
            if (resultado) {
                System.out.println("[OK] Cliente apagado (desativado) com sucesso");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao apagar cliente: " + e.getMessage());
            return false;
        }
    }

    public int obterTotal() {
        try {
            List<Cliente> clientes = listarTodos();
            return clientes.size();
        } catch (Exception e) {
            System.err.println("Erro ao contar clientes: " + e.getMessage());
            return 0;
        }
    }

    public int obterTotalDentistas() {
        try {
            List<Cliente> dentistas = listarDentistas();
            return dentistas.size();
        } catch (Exception e) {
            System.err.println("Erro ao contar dentistas: " + e.getMessage());
            return 0;
        }
    }

    public int obterTotalLaboratorios() {
        try {
            List<Cliente> labs = listarLaboratorios();
            return labs.size();
        } catch (Exception e) {
            System.err.println("Erro ao contar laboratórios: " + e.getMessage());
            return 0;
        }
    }
}