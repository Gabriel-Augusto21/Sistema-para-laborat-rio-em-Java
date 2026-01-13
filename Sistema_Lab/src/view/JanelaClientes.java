package view;

import controller.ClienteController;
import model.Cliente;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;


public class JanelaClientes extends JFrame {
    private ClienteController clienteCtrl;
    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private JTextField txtNome, txtCro, txtTelefone, txtEmail, txtEndereco;
    private JComboBox<String> cmbTipo;
    private JButton btnAdicionar, btnAtualizar, btnApagar, btnPesquisar, btnLimpar, btnRecarregar;
    private int idSelecionado = -1;
    
    private static final Color COR_FUNDO_GERAL = new Color(245, 245, 245);
    private static final Color COR_CINZA_ESCURO = new Color(90, 90, 90);
    private static final Color COR_CINZA_MEDIO = new Color(180, 180, 180);
    private static final Color COR_BRANCO = Color.WHITE;
    private static final Color COR_TEXTO = new Color(50, 50, 50);
    private static final Color COR_SELECAO = new Color(230, 230, 230);

    public JanelaClientes() {
        setTitle("Gerenciar Clientes");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        try {
            clienteCtrl = new ClienteController();
            configurarInterface();
            carregarDados();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao inicializar: " + e.getMessage());
        }
        
        setVisible(true);
    }

    private void configurarInterface() {
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(COR_FUNDO_GERAL);

        JPanel painelFormulario = criarPainelFormulario();
        add(painelFormulario, BorderLayout.NORTH);

        JPanel painelTabela = criarPainelTabela();
        add(painelTabela, BorderLayout.CENTER);

        JPanel painelBotoes = criarPainelBotoes();
        add(painelBotoes, BorderLayout.SOUTH);
    }

    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel();
        painel.setBackground(COR_BRANCO);
        painel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COR_CINZA_MEDIO));
        painel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 15, 12, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Linha 1
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        painel.add(criarLabel("NOME"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.2;
        painel.add(criarLabel("TIPO"), gbc);
        
        gbc.gridx = 2;
        gbc.weightx = 0.25;
        painel.add(criarLabel("CRO/CNPJ"), gbc);
        
        gbc.gridx = 3;
        gbc.weightx = 0.25;
        painel.add(criarLabel("TELEFONE"), gbc);

        // Linha 2 - Campos
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        txtNome = new JTextField();
        estilizarCampo(txtNome);
        painel.add(txtNome, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.2;
        cmbTipo = new JComboBox<>(new String[]{"dentista", "laboratorio"});
        estilizarComboBox(cmbTipo);
        painel.add(cmbTipo, gbc);
        
        gbc.gridx = 2;
        gbc.weightx = 0.25;
        txtCro = new JTextField();
        estilizarCampo(txtCro);
        painel.add(txtCro, gbc);
        
        gbc.gridx = 3;
        gbc.weightx = 0.25;
        txtTelefone = new JTextField();
        estilizarCampo(txtTelefone);
        painel.add(txtTelefone, gbc);

        // Linha 3
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.5;
        painel.add(criarLabel("EMAIL"), gbc);
        
        gbc.gridx = 2;
        gbc.weightx = 0.5;
        painel.add(criarLabel("ENDEREÇO"), gbc);

        // Linha 4 - Campos
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.5;
        txtEmail = new JTextField();
        estilizarCampo(txtEmail);
        painel.add(txtEmail, gbc);
        
        gbc.gridx = 2;
        gbc.weightx = 0.5;
        txtEndereco = new JTextField();
        estilizarCampo(txtEndereco);
        painel.add(txtEndereco, gbc);

        return painel;
    }

    private JPanel criarPainelTabela() {
        JPanel painel = new JPanel();
        painel.setLayout(new BorderLayout());
        painel.setBackground(COR_FUNDO_GERAL);
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        modeloTabela = new DefaultTableModel(
            new Object[]{"ID", "Nome", "Tipo", "CRO", "Telefone", "Email", "Endereço"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabela = new JTable(modeloTabela);
        estilizarTabela(tabela);
        
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selecionarLinha();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tabela);
        scrollPane.getViewport().setBackground(COR_BRANCO);
        painel.add(scrollPane, BorderLayout.CENTER);

        return painel;
    }

    private JPanel criarPainelBotoes() {
        JPanel painel = new JPanel();
        painel.setBackground(COR_BRANCO);
        painel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COR_CINZA_MEDIO));
        painel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 12));

        btnAdicionar = criarBotao("Adicionar");
        btnAdicionar.addActionListener(e -> adicionarCliente());
        painel.add(btnAdicionar);

        btnAtualizar = criarBotao("Atualizar");
        btnAtualizar.addActionListener(e -> atualizarCliente());
        painel.add(btnAtualizar);

        btnApagar = criarBotao("Apagar");
        btnApagar.addActionListener(e -> apagarCliente());
        painel.add(btnApagar);

        btnLimpar = criarBotao("Limpar");
        btnLimpar.addActionListener(e -> limparCampos());
        painel.add(btnLimpar);

        btnRecarregar = criarBotao("Recarregar");
        btnRecarregar.addActionListener(e -> carregarDados());
        painel.add(btnRecarregar);

        btnPesquisar = criarBotao("Pesquisar");
        btnPesquisar.addActionListener(e -> pesquisar());
        painel.add(btnPesquisar);

        return painel;
    }

    private JLabel criarLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(COR_CINZA_ESCURO);
        return label;
    }

    private void estilizarCampo(JTextField campo) {
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        campo.setBackground(COR_BRANCO);
        campo.setForeground(COR_TEXTO);
        campo.setBorder(BorderFactory.createLineBorder(COR_CINZA_MEDIO, 1));
    }

    private void estilizarComboBox(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        combo.setBackground(COR_BRANCO);
        combo.setForeground(COR_TEXTO);
    }

    private void estilizarTabela(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        table.setRowHeight(28);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));
        table.setBackground(COR_BRANCO);
        table.setSelectionBackground(COR_SELECAO);
        table.setSelectionForeground(COR_TEXTO);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(COR_CINZA_ESCURO);
        headerRenderer.setForeground(COR_BRANCO);
        headerRenderer.setFont(new Font("Segoe UI", Font.BOLD, 11));
        headerRenderer.setHorizontalAlignment(JLabel.LEFT);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        cellRenderer.setForeground(COR_TEXTO);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
    }

    private JButton criarBotao(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        botao.setBackground(COR_CINZA_ESCURO);
        botao.setForeground(COR_BRANCO);
        botao.setBorderPainted(false);
        botao.setFocusPainted(false);
        botao.setMargin(new Insets(8, 15, 8, 15));
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setOpaque(true);
        
        botao.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                botao.setBackground(new Color(70, 70, 70));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                botao.setBackground(COR_CINZA_ESCURO);
            }
        });
        
        return botao;
    }

    private void selecionarLinha() {
        int linha = tabela.getSelectedRow();
        if (linha >= 0) {
            idSelecionado = (Integer) modeloTabela.getValueAt(linha, 0);
            Cliente cliente = clienteCtrl.pesquisarPorId(idSelecionado);
            
            if (cliente != null) {
                txtNome.setText(cliente.getNome());
                cmbTipo.setSelectedItem(cliente.getTipo());
                txtCro.setText(cliente.getCro());
                txtTelefone.setText(cliente.getTelefone() != null ? cliente.getTelefone() : "");
                txtEmail.setText(cliente.getEmail() != null ? cliente.getEmail() : "");
                txtEndereco.setText(cliente.getEndereco() != null ? cliente.getEndereco() : "");
            }
        }
    }

    private void adicionarCliente() {
        if (txtNome.getText().isEmpty() || txtCro.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha Nome e CRO obrigatoriamente!");
            return;
        }

        int id = clienteCtrl.adicionarCliente(
            txtNome.getText(),
            (String) cmbTipo.getSelectedItem(),
            txtCro.getText(),
            txtTelefone.getText().isEmpty() ? null : txtTelefone.getText(),
            txtEmail.getText().isEmpty() ? null : txtEmail.getText(),
            txtEndereco.getText().isEmpty() ? null : txtEndereco.getText(),
            null
        );

        if (id > 0) {
            JOptionPane.showMessageDialog(this, "✓ Cliente adicionado com ID: " + id);
            limparCampos();
            carregarDados();
        } else {
            JOptionPane.showMessageDialog(this, "✗ Erro ao adicionar cliente", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarCliente() {
        if (idSelecionado <= 0) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente para atualizar");
            return;
        }

        if (clienteCtrl.editarCliente(
            idSelecionado,
            txtNome.getText().isEmpty() ? null : txtNome.getText(),
            cmbTipo.getSelectedItem() != null ? (String) cmbTipo.getSelectedItem() : null,
            txtCro.getText().isEmpty() ? null : txtCro.getText(),
            txtTelefone.getText().isEmpty() ? null : txtTelefone.getText(),
            txtEmail.getText().isEmpty() ? null : txtEmail.getText(),
            txtEndereco.getText().isEmpty() ? null : txtEndereco.getText(),
            null
        )) {
            JOptionPane.showMessageDialog(this, "✓ Cliente atualizado com sucesso");
            limparCampos();
            carregarDados();
        } else {
            JOptionPane.showMessageDialog(this, "✗ Erro ao atualizar cliente", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void apagarCliente() {
        if (idSelecionado <= 0) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente para apagar");
            return;
        }

        int opcao = JOptionPane.showConfirmDialog(this, "Tem certeza que deseja apagar?");
        if (opcao == JOptionPane.YES_OPTION) {
            if (clienteCtrl.apagarCliente(idSelecionado)) {
                JOptionPane.showMessageDialog(this, "✓ Cliente apagado com sucesso");
                limparCampos();
                carregarDados();
            } else {
                JOptionPane.showMessageDialog(this, "✗ Erro ao apagar cliente", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void pesquisar() {
        String nome = JOptionPane.showInputDialog(this, "Digite o nome a pesquisar:");
        if (nome == null || nome.isEmpty()) return;

        modeloTabela.setRowCount(0);
        List<Cliente> clientes = clienteCtrl.pesquisarPorNome(nome);
        
        for (Cliente c : clientes) {
            if (c != null) {
                modeloTabela.addRow(new Object[]{c.getId(), c.getNome(), c.getTipo(), c.getCro(), c.getTelefone(), c.getEmail(), c.getEndereco()});
            }
        }
        
        if (clientes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum cliente encontrado");
            carregarDados();
        }
    }

    private void limparCampos() {
        txtNome.setText("");
        cmbTipo.setSelectedIndex(0);
        txtCro.setText("");
        txtTelefone.setText("");
        txtEmail.setText("");
        txtEndereco.setText("");
        idSelecionado = -1;
        tabela.clearSelection();
    }

    private void carregarDados() {
        modeloTabela.setRowCount(0);
        List<Cliente> clientes = clienteCtrl.listarTodos();
        
        for (Cliente c : clientes) {
            if (c != null) {
                modeloTabela.addRow(new Object[]{c.getId(), c.getNome(), c.getTipo(), c.getCro(), c.getTelefone(), c.getEmail(), c.getEndereco()});
            }
        }
    }
}