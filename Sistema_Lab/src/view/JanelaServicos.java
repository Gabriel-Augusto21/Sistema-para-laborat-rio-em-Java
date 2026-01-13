package view;

import controller.ServicoController;
import controller.ClienteController;
import controller.PacienteController;
import model.Servico;
import model.Cliente;
import model.Paciente;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.HashMap;
import java.util.Map;


public class JanelaServicos extends JFrame {
    private ServicoController servicoCtrl;
    private ClienteController clienteCtrl;
    private PacienteController pacienteCtrl;
    
    private JTabbedPane abas;
    
    // Abas de Status
    private JTable tabelaRecebido, tabelaEmProducao, tabelaFinalizado, tabelaEntregue, tabelaCancelado, tabelaAtrasado;
    private DefaultTableModel modeloRecebido, modeloEmProducao, modeloFinalizado, modeloEntregue, modeloCancelado, modeloAtrasado;
    
    // Abas de Filtro (Dentista, Laboratório, Paciente)
    private JComboBox<String> cmbFiltrarDentista, cmbFiltrarLaboratorio, cmbFiltrarPaciente;
    private JTable tabelaDentista, tabelaLaboratorio, tabelaPaciente, tabelaTodos;
    private DefaultTableModel modeloDentista, modeloLaboratorio, modeloPaciente, modeloTodos;
    
    private JComboBox<String> cmbDentista;
    private JComboBox<String> cmbLaboratorio;
    private JComboBox<String> cmbPaciente;
    
    private JTextField txtTipo, txtMaterial, txtValor;
    private JComboBox<String> cmbStatus;
    private JSpinner spinnerData;
    
    private Map<String, Integer> mapDentistas = new HashMap<>();
    private Map<String, Integer> mapLaboratorios = new HashMap<>();
    private Map<String, Integer> mapPacientes = new HashMap<>();
    
    private JButton btnAdicionar, btnEditar, btnAtualizar, btnApagar, btnLimpar, btnRecarregar;
    private int idSelecionado = -1;
    
    private static final Color COR_FUNDO_GERAL = new Color(245, 245, 245);
    private static final Color COR_CINZA_ESCURO = new Color(90, 90, 90);
    private static final Color COR_CINZA_MEDIO = new Color(180, 180, 180);
    private static final Color COR_BRANCO = Color.WHITE;
    private static final Color COR_TEXTO = new Color(50, 50, 50);
    private static final Color COR_SELECAO = new Color(230, 230, 230);

    public JanelaServicos() {
        setTitle("Gerenciar Serviços");
        setSize(1500, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        try {
            servicoCtrl = new ServicoController();
            clienteCtrl = new ClienteController();
            pacienteCtrl = new PacienteController();
            configurarInterface();
            carregarDadosIniciais();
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

        abas = new JTabbedPane();
        abas.setBackground(COR_BRANCO);
        
        // Aba 1: Todos os Serviços
        abas.addTab("Todos", criarPainelTodosSErviços());
        
        // Aba 2: Por Status
        abas.addTab("Por Status", criarPainelPorStatus());
        
        // Aba 3: Por Dentista
        abas.addTab("Por Dentista", criarPainelPorDentista());
        
        // Aba 4: Por Laboratório
        abas.addTab("Por Laboratório", criarPainelPorLaboratorio());
        
        // Aba 5: Por Paciente
        abas.addTab("Por Paciente", criarPainelPorPaciente());
        
        add(abas, BorderLayout.CENTER);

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

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.2;
        painel.add(criarLabel("DENTISTA"), gbc);
        
        gbc.gridx = 1;
        painel.add(criarLabel("LABORATORIO"), gbc);
        
        gbc.gridx = 2;
        painel.add(criarLabel("PACIENTE"), gbc);
        
        gbc.gridx = 3;
        painel.add(criarLabel("TIPO"), gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.2;
        cmbDentista = new JComboBox<>();
        cmbDentista.addItem("(Nenhum)");
        carregarDentistas();
        estilizarComboBox(cmbDentista);
        painel.add(cmbDentista, gbc);
        
        gbc.gridx = 1;
        cmbLaboratorio = new JComboBox<>();
        cmbLaboratorio.addItem("(Nenhum)");
        carregarLaboratorios();
        estilizarComboBox(cmbLaboratorio);
        painel.add(cmbLaboratorio, gbc);
        
        gbc.gridx = 2;
        cmbPaciente = new JComboBox<>();
        cmbPaciente.addItem("(Nenhum)");
        carregarPacientes();
        estilizarComboBox(cmbPaciente);
        painel.add(cmbPaciente, gbc);
        
        gbc.gridx = 3;
        txtTipo = new JTextField();
        estilizarCampo(txtTipo);
        painel.add(txtTipo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        painel.add(criarLabel("MATERIAL"), gbc);
        
        gbc.gridx = 1;
        painel.add(criarLabel("VALOR"), gbc);
        
        gbc.gridx = 2;
        painel.add(criarLabel("STATUS"), gbc);
        
        gbc.gridx = 3;
        painel.add(criarLabel("DATA ENTREGA"), gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        txtMaterial = new JTextField();
        estilizarCampo(txtMaterial);
        painel.add(txtMaterial, gbc);
        
        gbc.gridx = 1;
        txtValor = new JTextField();
        estilizarCampo(txtValor);
        painel.add(txtValor, gbc);
        
        gbc.gridx = 2;
        cmbStatus = new JComboBox<>(new String[]{"Recebido", "Em producao", "Finalizado", "Entregue", "Cancelado"});
        estilizarComboBox(cmbStatus);
        painel.add(cmbStatus, gbc);
        
        gbc.gridx = 3;
        spinnerData = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinnerData, "dd/MM/yyyy");
        spinnerData.setEditor(editor);
        spinnerData.setValue(java.sql.Date.valueOf(LocalDate.now().plusDays(7)));
        painel.add(spinnerData, gbc);

        return painel;
    }

    private JPanel criarPainelTodosSErviços() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(COR_FUNDO_GERAL);
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        modeloTodos = new DefaultTableModel(
            new Object[]{"Tipo", "Dentista", "Laboratorio", "Paciente", "Status", "Entrada", "Saida", "Valor"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaTodos = new JTable(modeloTodos);
        estilizarTabela(tabelaTodos);
        
        tabelaTodos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selecionarLinha(tabelaTodos, modeloTodos);
            }
        });

        JScrollPane scrollPane = new JScrollPane(tabelaTodos);
        scrollPane.getViewport().setBackground(COR_BRANCO);
        painel.add(scrollPane, BorderLayout.CENTER);
        
        carregarTodosSErviços(modeloTodos);

        return painel;
    }

    private JPanel criarPainelPorStatus() {
        JPanel painel = new JPanel(new GridLayout(3, 2, 10, 10));
        painel.setBackground(COR_FUNDO_GERAL);
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        painel.add(criarPainelStatus("Recebido", "modeloRecebido"));
        painel.add(criarPainelStatus("Em producao", "modeloEmProducao"));
        painel.add(criarPainelStatus("Finalizado", "modeloFinalizado"));
        painel.add(criarPainelStatus("Entregue", "modeloEntregue"));
        painel.add(criarPainelStatus("Cancelado", "modeloCancelado"));
        painel.add(criarPainelStatus("Atrasado", "modeloAtrasado"));

        return painel;
    }

    private JPanel criarPainelStatus(String status, String nomeModelo) {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createTitledBorder(status));
        painel.setBackground(COR_BRANCO);

        DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Tipo", "Dentista", "Paciente", "Data Entrada", "Valor"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabela = new JTable(modelo);
        tabela.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        tabela.setRowHeight(24);
        
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selecionarLinha(tabela, modelo);
            }
        });

        JScrollPane scrollPane = new JScrollPane(tabela);
        painel.add(scrollPane, BorderLayout.CENTER);
        
        if (nomeModelo.equals("modeloRecebido")) modeloRecebido = modelo;
        else if (nomeModelo.equals("modeloEmProducao")) modeloEmProducao = modelo;
        else if (nomeModelo.equals("modeloFinalizado")) modeloFinalizado = modelo;
        else if (nomeModelo.equals("modeloEntregue")) modeloEntregue = modelo;
        else if (nomeModelo.equals("modeloCancelado")) modeloCancelado = modelo;
        else if (nomeModelo.equals("modeloAtrasado")) modeloAtrasado = modelo;
        
        carregarPorStatus(status, modelo);

        return painel;
    }

    private JPanel criarPainelPorDentista() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(COR_FUNDO_GERAL);
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel painelFiltro = new JPanel();
        painelFiltro.setBackground(COR_BRANCO);
        cmbFiltrarDentista = new JComboBox<>();
        cmbFiltrarDentista.addItem("Selecionar Dentista");
        carregarDentistasFiltro();
        cmbFiltrarDentista.addActionListener(e -> carregarServicosDeItem(cmbFiltrarDentista, modeloDentista, "dentista"));
        painelFiltro.add(new JLabel("Dentista: "));
        painelFiltro.add(cmbFiltrarDentista);
        painel.add(painelFiltro, BorderLayout.NORTH);

        modeloDentista = new DefaultTableModel(
            new Object[]{"Tipo", "Status", "Paciente", "Data Entrada", "Valor"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaDentista = new JTable(modeloDentista);
        estilizarTabela(tabelaDentista);
        tabelaDentista.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selecionarLinha(tabelaDentista, modeloDentista);
            }
        });

        JScrollPane scrollPane = new JScrollPane(tabelaDentista);
        scrollPane.getViewport().setBackground(COR_BRANCO);
        painel.add(scrollPane, BorderLayout.CENTER);

        return painel;
    }

    private JPanel criarPainelPorLaboratorio() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(COR_FUNDO_GERAL);
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel painelFiltro = new JPanel();
        painelFiltro.setBackground(COR_BRANCO);
        cmbFiltrarLaboratorio = new JComboBox<>();
        cmbFiltrarLaboratorio.addItem("Selecionar Laboratório");
        carregarLaboratoriosFiltro();
        cmbFiltrarLaboratorio.addActionListener(e -> carregarServicosDeItem(cmbFiltrarLaboratorio, modeloLaboratorio, "laboratorio"));
        painelFiltro.add(new JLabel("Laboratório: "));
        painelFiltro.add(cmbFiltrarLaboratorio);
        painel.add(painelFiltro, BorderLayout.NORTH);

        modeloLaboratorio = new DefaultTableModel(
            new Object[]{"Tipo", "Status", "Dentista", "Data Entrada", "Valor"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaLaboratorio = new JTable(modeloLaboratorio);
        estilizarTabela(tabelaLaboratorio);
        tabelaLaboratorio.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selecionarLinha(tabelaLaboratorio, modeloLaboratorio);
            }
        });

        JScrollPane scrollPane = new JScrollPane(tabelaLaboratorio);
        scrollPane.getViewport().setBackground(COR_BRANCO);
        painel.add(scrollPane, BorderLayout.CENTER);

        return painel;
    }

    private JPanel criarPainelPorPaciente() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(COR_FUNDO_GERAL);
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel painelFiltro = new JPanel();
        painelFiltro.setBackground(COR_BRANCO);
        cmbFiltrarPaciente = new JComboBox<>();
        cmbFiltrarPaciente.addItem("Selecionar Paciente");
        carregarPacientesFiltro();
        cmbFiltrarPaciente.addActionListener(e -> carregarServicosDeItem(cmbFiltrarPaciente, modeloPaciente, "paciente"));
        painelFiltro.add(new JLabel("Paciente: "));
        painelFiltro.add(cmbFiltrarPaciente);
        painel.add(painelFiltro, BorderLayout.NORTH);

        modeloPaciente = new DefaultTableModel(
            new Object[]{"Tipo", "Status", "Dentista", "Data Entrada", "Valor"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaPaciente = new JTable(modeloPaciente);
        estilizarTabela(tabelaPaciente);
        tabelaPaciente.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selecionarLinha(tabelaPaciente, modeloPaciente);
            }
        });

        JScrollPane scrollPane = new JScrollPane(tabelaPaciente);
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
        btnAdicionar.addActionListener(e -> adicionarServico());
        painel.add(btnAdicionar);

        btnEditar = criarBotao("Editar");
        btnEditar.addActionListener(e -> editarServico());
        painel.add(btnEditar);

        btnAtualizar = criarBotao("Atualizar Status");
        btnAtualizar.addActionListener(e -> atualizarStatus());
        painel.add(btnAtualizar);

        btnApagar = criarBotao("Apagar");
        btnApagar.addActionListener(e -> apagarServico());
        painel.add(btnApagar);

        btnLimpar = criarBotao("Limpar");
        btnLimpar.addActionListener(e -> limparCampos());
        painel.add(btnLimpar);

        btnRecarregar = criarBotao("Recarregar");
        btnRecarregar.addActionListener(e -> recarregarTodas());
        painel.add(btnRecarregar);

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

    private void carregarDentistas() {
        List<Cliente> dentistas = clienteCtrl.listarDentistas();
        mapDentistas.clear();
        mapDentistas.put("(Nenhum)", -1);
        
        for (Cliente c : dentistas) {
            if (c != null) {
                String item = c.getNome();
                cmbDentista.addItem(item);
                mapDentistas.put(item, c.getId());
            }
        }
    }

    private void carregarLaboratorios() {
        List<Cliente> labs = clienteCtrl.listarLaboratorios();
        mapLaboratorios.clear();
        mapLaboratorios.put("(Nenhum)", -1);
        
        for (Cliente c : labs) {
            if (c != null) {
                String item = c.getNome();
                cmbLaboratorio.addItem(item);
                mapLaboratorios.put(item, c.getId());
            }
        }
    }

    private void carregarPacientes() {
        List<Paciente> pacientes = pacienteCtrl.listarTodos();
        mapPacientes.clear();
        mapPacientes.put("(Nenhum)", -1);
        
        for (Paciente p : pacientes) {
            if (p != null) {
                String item = p.getNome();
                cmbPaciente.addItem(item);
                mapPacientes.put(item, p.getId());
            }
        }
    }

    private void carregarDentistasFiltro() {
        List<Cliente> dentistas = clienteCtrl.listarDentistas();
        
        for (Cliente c : dentistas) {
            if (c != null) {
                cmbFiltrarDentista.addItem(c.getNome());
            }
        }
    }

    private void carregarLaboratoriosFiltro() {
        List<Cliente> labs = clienteCtrl.listarLaboratorios();
        
        for (Cliente c : labs) {
            if (c != null) {
                cmbFiltrarLaboratorio.addItem(c.getNome());
            }
        }
    }

    private void carregarPacientesFiltro() {
        List<Paciente> pacientes = pacienteCtrl.listarTodos();
        
        for (Paciente p : pacientes) {
            if (p != null) {
                cmbFiltrarPaciente.addItem(p.getNome());
            }
        }
    }

    private void carregarTodosSErviços(DefaultTableModel modelo) {
        modelo.setRowCount(0);
        List<Servico> servicos = servicoCtrl.listarTodos();

        for (Servico s : servicos) {
            if (s != null) {
                String dentista = nomePorId(mapDentistas, s.getIdDentista());
                String laboratorio = nomePorId(mapLaboratorios, s.getIdLaboratorio());
                String paciente = nomePorId(mapPacientes, s.getIdPaciente());

                modelo.addRow(new Object[]{
                    s.getTipoProtese(),
                    dentista,
                    laboratorio,
                    paciente,
                    s.getStatus(),
                    s.getDataEntrada(),
                    s.getDataPrevistaSaida(),
                    "R$ " + s.getValorServico()
                });
            }
        }
    }

    private void carregarPorStatus(String status, DefaultTableModel modelo) {
        modelo.setRowCount(0);
        
        List<Servico> servicos;
        
        if (status.equals("Atrasado")) {
            servicos = servicoCtrl.pesquisarAtrasados();
        } else {
            servicos = servicoCtrl.pesquisarPorStatus(status);
        }

        for (Servico s : servicos) {
            if (s != null) {
                String dentista = nomePorId(mapDentistas, s.getIdDentista());
                String paciente = nomePorId(mapPacientes, s.getIdPaciente());

                modelo.addRow(new Object[]{
                    s.getTipoProtese(),
                    dentista,
                    paciente,
                    s.getDataEntrada(),
                    "R$ " + s.getValorServico()
                });
            }
        }
    }

    private void carregarServicosDeItem(JComboBox<String> combo, DefaultTableModel modelo, String tipo) {
        modelo.setRowCount(0);
        String selecionado = combo.getSelectedItem().toString();
        
        if (selecionado.equals("Selecionar Dentista") || selecionado.equals("Selecionar Laboratório") || selecionado.equals("Selecionar Paciente")) {
            return;
        }

        List<Servico> servicos = new java.util.ArrayList<>();
        
        if (tipo.equals("dentista")) {
            int idDentista = mapDentistas.getOrDefault(selecionado, -1);
            servicos = servicoCtrl.pesquisarPorDentista(idDentista);
        } else if (tipo.equals("laboratorio")) {
            int idLab = mapLaboratorios.getOrDefault(selecionado, -1);
            servicos = servicoCtrl.pesquisarPorLaboratorio(idLab);
        } else if (tipo.equals("paciente")) {
            int idPaciente = mapPacientes.getOrDefault(selecionado, -1);
            servicos = servicoCtrl.pesquisarPorPaciente(idPaciente);
        }

        for (Servico s : servicos) {
            if (s != null) {
                String dentista = nomePorId(mapDentistas, s.getIdDentista());
                String paciente = nomePorId(mapPacientes, s.getIdPaciente());

                modelo.addRow(new Object[]{
                    s.getTipoProtese(),
                    s.getStatus(),
                    dentista,
                    paciente,
                    s.getDataEntrada(),
                    "R$ " + s.getValorServico()
                });
            }
        }
    }

    private void adicionarServico() {
        try {
            int idDentista = mapDentistas.getOrDefault(cmbDentista.getSelectedItem().toString(), -1);
            int idLab = mapLaboratorios.getOrDefault(cmbLaboratorio.getSelectedItem().toString(), -1);
            
            int idPaciente = -1;
            if (cmbPaciente.getSelectedItem() != null) {
                idPaciente = mapPacientes.getOrDefault(cmbPaciente.getSelectedItem().toString(), -1);
            }
            
            if (idDentista <= 0 && idLab <= 0 && idPaciente <= 0) {
                JOptionPane.showMessageDialog(this, 
                    "[ATENCAO] Preencha pelo menos UM:\n- Dentista\n- Laboratório\n- Paciente",
                    "Campo Obrigatório", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            java.util.Date dataSpinner = (java.util.Date) spinnerData.getValue();
            LocalDate dataSelecionada = new java.sql.Date(dataSpinner.getTime()).toLocalDate();
            
            BigDecimal valor = BigDecimal.ZERO;
            if (!txtValor.getText().isEmpty()) {
                try {
                    valor = new BigDecimal(txtValor.getText());
                } catch (Exception e) {
                    valor = BigDecimal.ZERO;
                }
            }
            
            int id = servicoCtrl.adicionarServico(
                idDentista,
                idLab,
                idPaciente,
                txtTipo.getText().isEmpty() ? "" : txtTipo.getText(),
                txtMaterial.getText().isEmpty() ? "" : txtMaterial.getText(),
                null,
                dataSelecionada,
                valor,
                null
            );

            if (id > 0) {
                JOptionPane.showMessageDialog(this, "[OK] Servico adicionado com ID: " + id);
                limparCampos();
                recarregarTodas();
            } else {
                JOptionPane.showMessageDialog(this, "[ERRO] Falha ao adicionar servico", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarServico() {
        if (idSelecionado <= 0) {
            JOptionPane.showMessageDialog(this, "Selecione um servico para editar");
            return;
        }

        try {
            java.util.Date dataSpinner = (java.util.Date) spinnerData.getValue();
            LocalDate dataSelecionada = new java.sql.Date(dataSpinner.getTime()).toLocalDate();
            
            BigDecimal valor = BigDecimal.ZERO;
            if (!txtValor.getText().isEmpty()) {
                try {
                    valor = new BigDecimal(txtValor.getText());
                } catch (Exception e) {
                    valor = BigDecimal.ZERO;
                }
            }
            
            boolean resultado = servicoCtrl.editarServico(
                idSelecionado,
                txtTipo.getText().isEmpty() ? "" : txtTipo.getText(),
                txtMaterial.getText().isEmpty() ? "" : txtMaterial.getText(),
                null,
                dataSelecionada,
                valor,
                null
            );

            if (resultado) {
                JOptionPane.showMessageDialog(this, "[OK] Serviço editado com sucesso");
                limparCampos();
                recarregarTodas();
            } else {
                JOptionPane.showMessageDialog(this, "[ERRO] Erro ao editar serviço", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarStatus() {
        if (idSelecionado <= 0) {
            JOptionPane.showMessageDialog(this, "Selecione um servico para atualizar");
            return;
        }

        if (servicoCtrl.atualizarStatus(idSelecionado, (String) cmbStatus.getSelectedItem())) {
            JOptionPane.showMessageDialog(this, "[OK] Status atualizado com sucesso");
            recarregarTodas();
        } else {
            JOptionPane.showMessageDialog(this, "[ERRO] Erro ao atualizar status", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void apagarServico() {
        if (idSelecionado <= 0) {
            JOptionPane.showMessageDialog(this, "Selecione um servico para apagar");
            return;
        }

        int opcao = JOptionPane.showConfirmDialog(this, "Tem certeza que deseja apagar?");
        if (opcao == JOptionPane.YES_OPTION) {
            if (servicoCtrl.apagarServico(idSelecionado)) {
                JOptionPane.showMessageDialog(this, "[OK] Servico apagado com sucesso");
                limparCampos();
                recarregarTodas();
            }
        }
    }

    private void selecionarLinha(JTable tabela, DefaultTableModel modelo) {
        int linha = tabela.getSelectedRow();
        if (linha >= 0) {
            // Busca na lista de servicos
            List<Servico> servicos = servicoCtrl.listarTodos();
            if (linha < servicos.size()) {
                idSelecionado = servicos.get(linha).getId();
                carregarServico(servicos.get(linha));
            }
        }
    }

    public void carregarServico(Servico servico) {
        if (servico == null) return;
        
        idSelecionado = servico.getId();
        
        for (String key : mapDentistas.keySet()) {
            if (mapDentistas.get(key) == servico.getIdDentista()) {
                cmbDentista.setSelectedItem(key);
                break;
            }
        }
        
        if (cmbDentista.getSelectedIndex() == 0 && servico.getIdDentista() <= 0) {
            cmbDentista.setSelectedIndex(0);
        }
        
        for (String key : mapLaboratorios.keySet()) {
            if (mapLaboratorios.get(key) == servico.getIdLaboratorio()) {
                cmbLaboratorio.setSelectedItem(key);
                break;
            }
        }
        
        if (cmbLaboratorio.getSelectedIndex() == 0 && servico.getIdLaboratorio() <= 0) {
            cmbLaboratorio.setSelectedIndex(0);
        }
        
        for (String key : mapPacientes.keySet()) {
            if (mapPacientes.get(key) == servico.getIdPaciente()) {
                cmbPaciente.setSelectedItem(key);
                break;
            }
        }
        
        txtTipo.setText(servico.getTipoProtese() != null ? servico.getTipoProtese() : "");
        txtMaterial.setText(servico.getMaterial() != null ? servico.getMaterial() : "");
        txtValor.setText(servico.getValorServico() != null ? servico.getValorServico().toString() : "0");
        cmbStatus.setSelectedItem(servico.getStatus());
        if (servico.getDataPrevistaSaida() != null) {
            spinnerData.setValue(java.sql.Date.valueOf(servico.getDataPrevistaSaida()));
        }
    }

    private void limparCampos() {
        cmbDentista.setSelectedIndex(0);
        cmbLaboratorio.setSelectedIndex(0);
        cmbPaciente.setSelectedIndex(0);
        txtTipo.setText("");
        txtMaterial.setText("");
        txtValor.setText("");
        cmbStatus.setSelectedIndex(0);
        spinnerData.setValue(java.sql.Date.valueOf(LocalDate.now().plusDays(7)));
        idSelecionado = -1;
    }

    private void recarregarTodas() {
        DefaultTableModel modeloTemp = new DefaultTableModel(
            new Object[]{"Tipo", "Dentista", "Laboratorio", "Paciente", "Status", "Entrada", "Saida", "Valor"}, 0
        );
        carregarTodosSErviços(modeloTemp);
        
        if (modeloRecebido != null) carregarPorStatus("Recebido", modeloRecebido);
        if (modeloEmProducao != null) carregarPorStatus("Em producao", modeloEmProducao);
        if (modeloFinalizado != null) carregarPorStatus("Finalizado", modeloFinalizado);
        if (modeloEntregue != null) carregarPorStatus("Entregue", modeloEntregue);
        if (modeloCancelado != null) carregarPorStatus("Cancelado", modeloCancelado);
        if (modeloAtrasado != null) carregarPorStatus("Atrasado", modeloAtrasado);
    }

    private String nomePorId(Map<String, Integer> mapa, int id) {
        if (id <= 0) return "Nenhum";
        for (Map.Entry<String, Integer> entry : mapa.entrySet()) {
            if (entry.getValue() == id) {
                return entry.getKey();
            }
        }
        return "Nenhum";
    }

    private void carregarDadosIniciais() {
        recarregarTodas();
    }
}