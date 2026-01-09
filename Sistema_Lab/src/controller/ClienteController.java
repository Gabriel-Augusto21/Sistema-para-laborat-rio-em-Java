package controller;

import dao.ClienteDAO;
import model.Cliente;
import java.util.List;

/**
 * Controller para Clientes (Dentistas e Laboratórios)
 * @author Laboratório de Próteses
 */
public class ClienteController {
    private ClienteDAO clienteDAO;

    public ClienteController() {
        this.clienteDAO = new ClienteDAO();
    }

    public int criarCliente(Cliente cliente) {
        String erro = validarDadosCliente(cliente);
        if (!erro.isEmpty()) {
            System.err.println("Erro de validação: " + erro);
            return -1;
        }

        int id = clienteDAO.criar(cliente);
        if (id > 0) {
            System.out.println("✓ Cliente registrado com sucesso");
        }
        return id;
    }

    public boolean atualizarCliente(Cliente cliente) {
        Cliente existente = clienteDAO.obterPorId(cliente.getId());
        if (existente == null) {
            System.err.println("Cliente não encontrado");
            return false;
        }

        String erro = validarDadosCliente(cliente);
        if (!erro.isEmpty()) {
            System.err.println("Erro de validação: " + erro);
            return false;
        }

        return clienteDAO.atualizar(cliente);
    }

    public List<Cliente> listarTodosClientes() {
        return clienteDAO.listarTodos();
    }

    public List<Cliente> listarDentistas() {
        return clienteDAO.listarPorTipo("dentista");
    }

    public List<Cliente> listarLaboratorios() {
        return clienteDAO.listarPorTipo("laboratorio");
    }

    public List<Cliente> buscarClientesPorNome(String nome) {
        return clienteDAO.buscarPorNome(nome);
    }

    public Cliente obterCliente(int id) {
        return clienteDAO.obterPorId(id);
    }

    public Cliente obterClientePorCro(String cro) {
        return clienteDAO.obterPorCro(cro);
    }

    public int obterTotalClientes() {
        return clienteDAO.contarTodos();
    }

    public int obterTotalDentistas() {
        return clienteDAO.contarPorTipo("dentista");
    }

    public int obterTotalLaboratorios() {
        return clienteDAO.contarPorTipo("laboratorio");
    }

    public boolean ativarCliente(int id) {
        return clienteDAO.ativar(id);
    }

    public boolean desativarCliente(int id) {
        return clienteDAO.desativar(id);
    }

    private String validarDadosCliente(Cliente cliente) {
        StringBuilder erros = new StringBuilder();

        if (cliente.getNome() == null || cliente.getNome().trim().isEmpty()) {
            erros.append("Nome obrigatório. ");
        }

        if (cliente.getTipo() == null || cliente.getTipo().trim().isEmpty()) {
            erros.append("Tipo obrigatório (dentista/laboratorio). ");
        } else if (!cliente.getTipo().equals("dentista") && !cliente.getTipo().equals("laboratorio")) {
            erros.append("Tipo inválido (deve ser 'dentista' ou 'laboratorio'). ");
        }

        if (cliente.getCro() == null || cliente.getCro().trim().isEmpty()) {
            erros.append("CRO/CNPJ obrigatório. ");
        }

        if (cliente.getTelefone() != null && !cliente.getTelefone().trim().isEmpty()) {
            if (!validarTelefone(cliente.getTelefone())) {
                erros.append("Telefone com formato inválido. ");
            }
        }

        if (cliente.getEmail() != null && !cliente.getEmail().trim().isEmpty()) {
            if (!validarEmail(cliente.getEmail())) {
                erros.append("Email inválido. ");
            }
        }

        return erros.toString();
    }

    private boolean validarTelefone(String telefone) {
        return telefone.matches("\\d{10,11}");
    }

    private boolean validarEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
}