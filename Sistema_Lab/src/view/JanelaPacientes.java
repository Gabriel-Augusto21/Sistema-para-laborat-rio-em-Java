package view;

import controller.PacienteController;
import model.Paciente;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;


public class JanelaPacientes extends JFrame {
    private PacienteController pacienteCtrl;
    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private JTextField txtNome, txtCpf, txtTelefone, txtEmail, txtEndereco;
    private JButton btnAdicionar, btnAtualizar, btnApagar, btnPesquisar, btnLimpar, btnRecarregar;
    private int idSelecionado = -1;

    private static final Color COR_FUNDO_GERAL = new Color(245, 245, 245);
    private static final Color COR_CINZA_ESCURO = new Color(90, 90, 90);
    private static final Color COR_CINZA_MEDIO = new Color(180, 180, 180);
    private static final Color COR_BRANCO = Color.WHITE;
    private static final Color COR_TEXTO = new Color(50, 50, 50);
    private static final Color COR_SELECAO = new Color(230, 230, 230);

    public JanelaPacientes() {
        setTitle("Gerenciar Pacientes");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        try {
            pacienteCtrl = new PacienteController();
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

        // Linha 1 - Labels
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.25;
        painel.add(criarLabel("NOME"), gbc);
        
        gbc.gridx = 1;
        painel.add(criarLabel("CPF"), gbc);
        
        gbc.gridx = 2;
        painel.add(criarLabel("TELEFONE"), gbc);
        
        gbc.gridx = 3;
        painel.add(criarLabel("EMAIL"), gbc);

        // Linha 2 - Campos
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.25;
        txtNome = new JTextField();
        estilizarCampo(txtNome);
        painel.add(txtNome, gbc);
        
        gbc.gridx = 1;
        txtCpf = new JTextField();
        estilizarCampo(txtCpf);
        painel.add(txtCpf, gbc);
        
        gbc.gridx = 2;
        txtTelefone = new JTextField();
        estilizarCampo(txtTelefone);
        painel.add(txtTelefone, gbc);
        
        gbc.gridx = 3;
        txtEmail = new JTextField();
        estilizarCampo(txtEmail);
        painel.add(txtEmail, gbc);

        // Linha 3 - Label Endereço
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 4;
        painel.add(criarLabel("ENDEREÇO"), gbc);

        // Linha 4 - Campo Endereço
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 4;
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
            new Object[]{"ID", "Nome", "CPF", "Telefone", "Email", "Endereço"}, 0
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
        btnAdicionar.addActionListener(e -> adicionarPaciente());
        painel.add(btnAdicionar);

        btnAtualizar = criarBotao("Atualizar");
        btnAtualizar.addActionListener(e -> atualizarPaciente());
        painel.add(btnAtualizar);

        btnApagar = criarBotao("Apagar");
        btnApagar.addActionListener(e -> apagarPaciente());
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
            Paciente paciente = pacienteCtrl.pesquisarPorId(idSelecionado);
            
            if (paciente != null) {
                txtNome.setText(paciente.getNome());
                txtCpf.setText(paciente.getCpf());
                txtTelefone.setText(paciente.getTelefone() != null ? paciente.getTelefone() : "");
                txtEmail.setText(paciente.getEmail() != null ? paciente.getEmail() : "");
                txtEndereco.setText(paciente.getEndereco() != null ? paciente.getEndereco() : "");
            }
        }
    }

    private void adicionarPaciente() {
        if (txtNome.getText().isEmpty() || txtCpf.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha Nome e CPF obrigatoriamente!");
            return;
        }

        int id = pacienteCtrl.adicionarPaciente(
            txtNome.getText(),
            txtCpf.getText(),
            txtTelefone.getText().isEmpty() ? null : txtTelefone.getText(),
            txtEmail.getText().isEmpty() ? null : txtEmail.getText(),
            txtEndereco.getText().isEmpty() ? null : txtEndereco.getText(),
            null,
            null
        );

        if (id > 0) {
            JOptionPane.showMessageDialog(this, "✓ Paciente adicionado com ID: " + id);
            limparCampos();
            carregarDados();
        } else {
            JOptionPane.showMessageDialog(this, "✗ Erro ao adicionar paciente", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarPaciente() {
        if (idSelecionado <= 0) {
            JOptionPane.showMessageDialog(this, "Selecione um paciente para atualizar");
            return;
        }

        if (pacienteCtrl.editarPaciente(
            idSelecionado,
            txtNome.getText().isEmpty() ? null : txtNome.getText(),
            txtCpf.getText().isEmpty() ? null : txtCpf.getText(),
            txtTelefone.getText().isEmpty() ? null : txtTelefone.getText(),
            txtEmail.getText().isEmpty() ? null : txtEmail.getText(),
            txtEndereco.getText().isEmpty() ? null : txtEndereco.getText(),
            null,
            null
        )) {
            JOptionPane.showMessageDialog(this, "✓ Paciente atualizado com sucesso");
            limparCampos();
            carregarDados();
        } else {
            JOptionPane.showMessageDialog(this, "✗ Erro ao atualizar paciente", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void apagarPaciente() {
        if (idSelecionado <= 0) {
            JOptionPane.showMessageDialog(this, "Selecione um paciente para apagar");
            return;
        }

        int opcao = JOptionPane.showConfirmDialog(this, "Tem certeza que deseja apagar?");
        if (opcao == JOptionPane.YES_OPTION) {
            if (pacienteCtrl.apagarPaciente(idSelecionado)) {
                JOptionPane.showMessageDialog(this, "✓ Paciente apagado com sucesso");
                limparCampos();
                carregarDados();
            }
        }
    }

    private void pesquisar() {
        String nome = JOptionPane.showInputDialog(this, "Digite o nome a pesquisar:");
        if (nome == null || nome.isEmpty()) return;

        modeloTabela.setRowCount(0);
        List<Paciente> pacientes = pacienteCtrl.pesquisarPorNome(nome);
        
        for (Paciente p : pacientes) {
            if (p != null) {
                modeloTabela.addRow(new Object[]{p.getId(), p.getNome(), p.getCpf(), p.getTelefone(), p.getEmail(), p.getEndereco()});
            }
        }
        
        if (pacientes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum paciente encontrado");
            carregarDados();
        }
    }

    private void limparCampos() {
        txtNome.setText("");
        txtCpf.setText("");
        txtTelefone.setText("");
        txtEmail.setText("");
        txtEndereco.setText("");
        idSelecionado = -1;
        tabela.clearSelection();
    }

    private void carregarDados() {
        modeloTabela.setRowCount(0);
        List<Paciente> pacientes = pacienteCtrl.listarTodos();
        
        for (Paciente p : pacientes) {
            if (p != null) {
                modeloTabela.addRow(new Object[]{p.getId(), p.getNome(), p.getCpf(), p.getTelefone(), p.getEmail(), p.getEndereco()});
            }
        }
    }
}