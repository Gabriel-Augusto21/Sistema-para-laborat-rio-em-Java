package view;

import controller.ClienteController;
import model.Cliente;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class JanelaClientes extends JDialog {
    private ClienteController clienteController;
    private JTable tabelaClientes;
    private DefaultTableModel modeloTabela;

    public JanelaClientes(JFrame parent) {
        super(parent, "Clientes (Dentistas e Laboratórios)", true);
        
        try {
            this.clienteController = new ClienteController();
        } catch (Exception e) {
            System.err.println("Erro ao inicializar controller: " + e.getMessage());
            this.clienteController = null;
        }
        
        setSize(1000, 600);
        setLocationRelativeTo(parent);
        criarInterface();
        
        if (clienteController != null) {
            carregarDados();
        }
    }

    private void criarInterface() {
        JPanel painelPrincipal = new JPanel(new BorderLayout(10, 10));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel painelBotoes = criarPainelBotoes();
        painelPrincipal.add(painelBotoes, BorderLayout.NORTH);

        JPanel painelTabela = criarPainelTabela();
        painelPrincipal.add(painelTabela, BorderLayout.CENTER);

        add(painelPrincipal);
    }

    private JPanel criarPainelBotoes() {
        JPanel painel = new JPanel();
        painel.setLayout(new FlowLayout(FlowLayout.LEFT));

        JButton botaoNovo = new JButton("Novo Cliente");
        botaoNovo.addActionListener(e -> abrirTelaNovoCliente());

        JButton botaoEditar = new JButton("Editar");
        botaoEditar.addActionListener(e -> editarCliente());

        JButton botaoRefresh = new JButton("Atualizar");
        botaoRefresh.addActionListener(e -> carregarDados());

        JButton botaoFiltro = new JButton("Filtrar por Tipo");
        botaoFiltro.addActionListener(e -> mostrarFiltro());

        painel.add(botaoNovo);
        painel.add(botaoEditar);
        painel.add(botaoRefresh);
        painel.add(botaoFiltro);

        return painel;
    }

    private JPanel criarPainelTabela() {
        JPanel painel = new JPanel(new BorderLayout());

        modeloTabela = new DefaultTableModel(
            new String[]{"ID", "Nome", "Tipo", "CRO/CNPJ", "Telefone", "Email"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaClientes = new JTable(modeloTabela);
        tabelaClientes.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tabelaClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(tabelaClientes);
        painel.add(scrollPane, BorderLayout.CENTER);

        return painel;
    }

    private void carregarDados() {
        if (clienteController == null) {
            JOptionPane.showMessageDialog(this, "Erro ao conectar ao banco de dados");
            return;
        }
        
        try {
            modeloTabela.setRowCount(0);
            List<Cliente> clientes = clienteController.listarTodosClientes();
            
            if (clientes == null || clientes.isEmpty()) {
                return;
            }

            for (Cliente cliente : clientes) {
                if (cliente != null) {
                    modeloTabela.addRow(new Object[]{
                        cliente.getId(),
                        cliente.getNome() != null ? cliente.getNome() : "",
                        cliente.getTipo() != null ? cliente.getTipo() : "",
                        cliente.getCro() != null ? cliente.getCro() : "",
                        cliente.getTelefone() != null ? cliente.getTelefone() : "N/A",
                        cliente.getEmail() != null ? cliente.getEmail() : "N/A"
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao carregar dados: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Erro ao carregar clientes");
        }
    }

    private void abrirTelaNovoCliente() {
        if (clienteController == null) {
            JOptionPane.showMessageDialog(this, "Sistema não inicializado");
            return;
        }
        
        JDialog dialog = new JDialog(this, "Novo Cliente", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        painel.add(new JLabel("Nome:"));
        JTextField txtNome = new JTextField(20);
        painel.add(txtNome);
        
        painel.add(new JLabel("Tipo:"));
        JComboBox<String> cbTipo = new JComboBox<>(new String[]{"dentista", "laboratorio"});
        painel.add(cbTipo);
        
        painel.add(new JLabel("CRO/CNPJ:"));
        JTextField txtCro = new JTextField(20);
        painel.add(txtCro);
        
        painel.add(new JLabel("Telefone:"));
        JTextField txtTelefone = new JTextField(20);
        painel.add(txtTelefone);
        
        painel.add(new JLabel("Email:"));
        JTextField txtEmail = new JTextField(20);
        painel.add(txtEmail);
        
        JButton btnSalvar = new JButton("Salvar");
        btnSalvar.addActionListener(e -> {
            try {
                if (txtNome.getText().trim().isEmpty() || txtCro.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Nome e CRO são obrigatórios");
                    return;
                }
                
                Cliente cliente = new Cliente();
                cliente.setNome(txtNome.getText());
                cliente.setTipo((String) cbTipo.getSelectedItem());
                cliente.setCro(txtCro.getText());
                cliente.setTelefone(txtTelefone.getText());
                cliente.setEmail(txtEmail.getText());
                
                int id = clienteController.criarCliente(cliente);
                if (id > 0) {
                    JOptionPane.showMessageDialog(dialog, "Cliente criado com sucesso!");
                    carregarDados();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Erro ao criar cliente");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Erro: " + ex.getMessage());
            }
        });
        
        painel.add(btnSalvar);
        dialog.add(painel);
        dialog.setVisible(true);
    }

    private void editarCliente() {
        int linha = tabelaClientes.getSelectedRow();
        if (linha >= 0) {
            JOptionPane.showMessageDialog(this, "Edição em desenvolvimento");
        } else {
            JOptionPane.showMessageDialog(this, "Selecione um cliente para editar");
        }
    }

    private void mostrarFiltro() {
        if (clienteController == null) {
            JOptionPane.showMessageDialog(this, "Sistema não inicializado");
            return;
        }
        
        String[] opcoes = {"Dentistas", "Laboratórios", "Todos"};
        int escolha = JOptionPane.showOptionDialog(this,
            "Filtrar por tipo:", "Filtro",
            JOptionPane.YES_NO_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null, opcoes, opcoes[2]);

        if (escolha == 0) {
            filtrarPorTipo("dentista");
        } else if (escolha == 1) {
            filtrarPorTipo("laboratorio");
        } else if (escolha == 2) {
            carregarDados();
        }
    }

    private void filtrarPorTipo(String tipo) {
        if (clienteController == null) {
            JOptionPane.showMessageDialog(this, "Sistema não inicializado");
            return;
        }
        
        try {
            modeloTabela.setRowCount(0);
            List<Cliente> clientes = clienteController.listarPorTipo(tipo);
            
            if (clientes == null || clientes.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nenhum cliente encontrado");
                return;
            }

            for (Cliente cliente : clientes) {
                if (cliente != null) {
                    modeloTabela.addRow(new Object[]{
                        cliente.getId(),
                        cliente.getNome() != null ? cliente.getNome() : "",
                        cliente.getTipo() != null ? cliente.getTipo() : "",
                        cliente.getCro() != null ? cliente.getCro() : "",
                        cliente.getTelefone() != null ? cliente.getTelefone() : "N/A",
                        cliente.getEmail() != null ? cliente.getEmail() : "N/A"
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao filtrar: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Erro ao filtrar clientes");
        }
    }
}