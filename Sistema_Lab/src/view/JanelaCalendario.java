package view;

import controller.ServicoController;
import controller.PacienteController;
import model.Servico;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.HashMap;
import java.util.Map;


public class JanelaCalendario extends JFrame {
    private ServicoController servicoCtrl;
    private PacienteController pacienteCtrl;
    
    private JPanel painelCalendarioBotoes;
    private JLabel lblMesAno;
    private LocalDate dataAtual;
    private LocalDate dataSelecionada;
    
    private Map<LocalDate, List<Servico>> servicosPorDia = new HashMap<>();
    private Map<LocalDate, List<Servico>> entregasPorDia = new HashMap<>();
    private Map<Integer, String> cachePacientes = new HashMap<>();
    
    private JTable tabelaServicos;
    private DefaultTableModel modeloTabela;
    
    private static final Color COR_FUNDO_GERAL = new Color(245, 245, 245);
    private static final Color COR_CINZA_ESCURO = new Color(90, 90, 90);
    private static final Color COR_CINZA_MEDIO = new Color(180, 180, 180);
    private static final Color COR_BRANCO = Color.WHITE;
    private static final Color COR_TEXTO = new Color(50, 50, 50);
    private static final Color COR_SELECAO = new Color(230, 230, 230);
    private static final Color COR_AZUL = new Color(0, 150, 255);
    private static final Color COR_LARANJA = new Color(255, 100, 0);

    public JanelaCalendario() {
        setTitle("Calendário de Serviços");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        try {
            servicoCtrl = new ServicoController();
            pacienteCtrl = new PacienteController();
            dataAtual = LocalDate.now();
            dataSelecionada = LocalDate.now();
            carregarCachePacientes();
            configurarInterface();
            carregarServicosDoMes();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao inicializar: " + e.getMessage());
        }
        
        setVisible(true);
    }

    private void carregarCachePacientes() {
        List<model.Paciente> pacientes = pacienteCtrl.listarTodos();
        for (model.Paciente p : pacientes) {
            if (p != null) {
                cachePacientes.put(p.getId(), p.getNome());
            }
        }
    }

    private void configurarInterface() {
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(COR_FUNDO_GERAL);

        JPanel painelCalendario = criarPainelCalendario();
        add(painelCalendario, BorderLayout.WEST);

        JPanel painelServicos = criarPainelServicos();
        add(painelServicos, BorderLayout.CENTER);
    }

    private JPanel criarPainelCalendario() {
        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBackground(COR_BRANCO);
        painel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, COR_CINZA_MEDIO));
        painel.setPreferredSize(new Dimension(300, 700));

        JPanel painelNav = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        painelNav.setBackground(COR_BRANCO);
        painelNav.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COR_CINZA_MEDIO));

        JButton btnMesAnterior = criarBotaoMini("<");
        btnMesAnterior.addActionListener(e -> mudarMes(-1));
        painelNav.add(btnMesAnterior);

        lblMesAno = new JLabel();
        lblMesAno.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMesAno.setForeground(COR_CINZA_ESCURO);
        atualizarLabelMes();
        painelNav.add(lblMesAno);

        JButton btnProximoMes = criarBotaoMini(">");
        btnProximoMes.addActionListener(e -> mudarMes(1));
        painelNav.add(btnProximoMes);

        painel.add(painelNav, BorderLayout.NORTH);

        painelCalendarioBotoes = new JPanel(new GridLayout(7, 7, 2, 2));
        painelCalendarioBotoes.setBackground(COR_FUNDO_GERAL);
        painelCalendarioBotoes.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        String[] diasSemana = {"Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sab"};
        for (String dia : diasSemana) {
            JLabel lblDia = new JLabel(dia, JLabel.CENTER);
            lblDia.setFont(new Font("Segoe UI", Font.BOLD, 10));
            lblDia.setForeground(COR_CINZA_ESCURO);
            painelCalendarioBotoes.add(lblDia);
        }

        painel.add(painelCalendarioBotoes, BorderLayout.CENTER);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 10));
        painelBotoes.setBackground(COR_BRANCO);
        painelBotoes.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COR_CINZA_MEDIO));

        JButton btnHoje = criarBotao("Hoje");
        btnHoje.addActionListener(e -> voltarParaHoje());
        painelBotoes.add(btnHoje);

        JButton btnFechar = criarBotao("Fechar");
        btnFechar.addActionListener(e -> dispose());
        painelBotoes.add(btnFechar);

        painel.add(painelBotoes, BorderLayout.SOUTH);

        return painel;
    }

    private JPanel criarPainelServicos() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(COR_FUNDO_GERAL);
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblInfo = new JLabel();
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblInfo.setForeground(COR_CINZA_ESCURO);
        atualizarLabelInfo(lblInfo);
        painel.add(lblInfo, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(
            new Object[]{"Tipo", "Paciente", "Status", "Valor", "Tipo Evento"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaServicos = new JTable(modeloTabela);
        estilizarTabela(tabelaServicos);
        
        tabelaServicos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    abrirServicoEmEdicao();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tabelaServicos);
        scrollPane.getViewport().setBackground(COR_BRANCO);
        painel.add(scrollPane, BorderLayout.CENTER);

        JPanel painelBaixo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        painelBaixo.setBackground(COR_BRANCO);
        painelBaixo.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COR_CINZA_MEDIO));

        JButton btnEditar = criarBotao("Editar");
        btnEditar.addActionListener(e -> abrirServicoEmEdicao());
        painelBaixo.add(btnEditar);

        painel.add(painelBaixo, BorderLayout.SOUTH);

        return painel;
    }

    private void atualizarLabelMes() {
        String[] meses = {"Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
                          "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};
        lblMesAno.setText(meses[dataAtual.getMonthValue() - 1] + " de " + dataAtual.getYear());
    }

    private void atualizarLabelInfo(JLabel lbl) {
        String[] diasSemana = {"Domingo", "Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado"};
        String diaSemana = diasSemana[dataSelecionada.getDayOfWeek().getValue() % 7];
        lbl.setText("Serviços de " + diaSemana + ", " + dataSelecionada.getDayOfMonth() + 
                   " de " + obterMesExtenso(dataSelecionada.getMonthValue()));
    }

    private String obterMesExtenso(int mes) {
        String[] meses = {"janeiro", "fevereiro", "março", "abril", "maio", "junho",
                          "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"};
        return meses[mes - 1];
    }

    private void mudarMes(int direcao) {
        dataAtual = dataAtual.plusMonths(direcao);
        atualizarLabelMes();
        carregarServicosDoMes();
    }

    private void voltarParaHoje() {
        dataAtual = LocalDate.now();
        dataSelecionada = LocalDate.now();
        atualizarLabelMes();
        carregarServicosDoMes();
        atualizarCalendario();
    }

    private void carregarServicosDoMes() {
        servicosPorDia.clear();
        entregasPorDia.clear();
        
        LocalDate primeiroDia = LocalDate.of(dataAtual.getYear(), dataAtual.getMonthValue(), 1);
        LocalDate ultimoDia = primeiroDia.withDayOfMonth(primeiroDia.lengthOfMonth());
        
        List<Servico> todosServicos = servicoCtrl.pesquisarPorPeriodo(primeiroDia, ultimoDia);
        
        for (Servico s : todosServicos) {
            if (s != null) {
                LocalDate dataEntrada = s.getDataEntrada();
                servicosPorDia.computeIfAbsent(dataEntrada, k -> new java.util.ArrayList<>()).add(s);
                
                LocalDate dataSaida = s.getDataPrevistaSaida();
                entregasPorDia.computeIfAbsent(dataSaida, k -> new java.util.ArrayList<>()).add(s);
            }
        }
        
        atualizarCalendario();
        carregarServicosDodia(dataSelecionada);
    }

    private void carregarServicosDodia(LocalDate data) {
        modeloTabela.setRowCount(0);
        
        List<Servico> servicosEntrada = servicosPorDia.getOrDefault(data, new java.util.ArrayList<>());
        for (Servico s : servicosEntrada) {
            if (s != null) {
                String nomePaciente = cachePacientes.getOrDefault(s.getIdPaciente(), "Desconhecido");
                modeloTabela.addRow(new Object[]{
                    s.getTipoProtese(),
                    nomePaciente,
                    s.getStatus(),
                    "R$ " + String.format("%.2f", s.getValorServico()),
                    "Entrada"
                });
            }
        }
        
        List<Servico> entregasDay = entregasPorDia.getOrDefault(data, new java.util.ArrayList<>());
        for (Servico s : entregasDay) {
            if (s != null) {
                if (!servicosEntrada.contains(s)) {
                    String nomePaciente = cachePacientes.getOrDefault(s.getIdPaciente(), "Desconhecido");
                    modeloTabela.addRow(new Object[]{
                        s.getTipoProtese(),
                        nomePaciente,
                        s.getStatus(),
                        "R$ " + String.format("%.2f", s.getValorServico()),
                        "Entrega"
                    });
                } else {
                    for (int i = 0; i < modeloTabela.getRowCount(); i++) {
                        if (modeloTabela.getValueAt(i, 0).equals(s.getTipoProtese()) &&
                            modeloTabela.getValueAt(i, 1).equals(cachePacientes.getOrDefault(s.getIdPaciente(), "Desconhecido"))) {
                            modeloTabela.setValueAt("Entrada + Entrega", i, 4);
                            break;
                        }
                    }
                }
            }
        }
    }

    private void atualizarCalendario() {
        painelCalendarioBotoes.removeAll();
        
        String[] diasSemana = {"Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sab"};
        for (String dia : diasSemana) {
            JLabel lblDia = new JLabel(dia, JLabel.CENTER);
            lblDia.setFont(new Font("Segoe UI", Font.BOLD, 10));
            lblDia.setForeground(COR_CINZA_ESCURO);
            painelCalendarioBotoes.add(lblDia);
        }
        
        int mes = dataAtual.getMonthValue();
        int ano = dataAtual.getYear();
        LocalDate primeiroDia = LocalDate.of(ano, mes, 1);
        int diaSemana = primeiroDia.getDayOfWeek().getValue() % 7;
        int diasNoMes = primeiroDia.lengthOfMonth();

        for (int i = 0; i < diaSemana; i++) {
            painelCalendarioBotoes.add(new JLabel(""));
        }

        for (int i = 0; i < diasNoMes; i++) {
            LocalDate data = LocalDate.of(ano, mes, i + 1);
            JPanel painelDia = criarPainelDia(data, i + 1);
            painelCalendarioBotoes.add(painelDia);
        }

        painelCalendarioBotoes.revalidate();
        painelCalendarioBotoes.repaint();
    }

    private JPanel criarPainelDia(LocalDate data, int dia) {
        JPanel painel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            }
        };
        
        painel.setBackground(COR_BRANCO);
        painel.setBorder(BorderFactory.createLineBorder(COR_CINZA_MEDIO, 1));
        painel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        if (data.equals(dataSelecionada)) {
            painel.setBackground(new Color(0, 100, 200));
        } else if (data.equals(LocalDate.now())) {
            painel.setBackground(new Color(200, 255, 200));
        }
        
        JLabel lblDia = new JLabel(String.valueOf(dia), JLabel.CENTER);
        if (data.equals(dataSelecionada)) {
            lblDia.setForeground(Color.WHITE);
            lblDia.setFont(new Font("Segoe UI", Font.BOLD, 11));
        } else {
            lblDia.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblDia.setForeground(COR_TEXTO);
        }
        painel.add(lblDia, BorderLayout.NORTH);
        
        JPanel painelIndicadores = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int y = 22;
                int x = 5;
                
                List<Servico> servicos = servicosPorDia.get(data);
                if (servicos != null && !servicos.isEmpty()) {
                    int count = Math.min(servicos.size(), 3);
                    for (int i = 0; i < count; i++) {
                        g2.setColor(COR_AZUL);
                        g2.fillOval(x + (i * 8), y, 6, 6);
                    }
                }
                
                List<Servico> entregas = entregasPorDia.get(data);
                if (entregas != null && !entregas.isEmpty()) {
                    int count = Math.min(entregas.size(), 3);
                    for (int i = 0; i < count; i++) {
                        g2.setColor(COR_LARANJA);
                        g2.fillOval(x + (i * 8), y + 8, 6, 6);
                    }
                }
            }
        };
        painelIndicadores.setOpaque(false);
        painelIndicadores.setPreferredSize(new Dimension(30, 30));
        painel.add(painelIndicadores, BorderLayout.CENTER);
        
        painel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dataSelecionada = data;
                atualizarCalendario();
                carregarServicosDodia(dataSelecionada);
                JLabel lbl = new JLabel();
                atualizarLabelInfo(lbl);
            }
        });
        
        return painel;
    }

    private void abrirServicoEmEdicao() {
        int linha = tabelaServicos.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um serviço");
            return;
        }

        String tipo = (String) modeloTabela.getValueAt(linha, 0);
        String paciente = (String) modeloTabela.getValueAt(linha, 1);
        
        Integer idPaciente = null;
        for (Map.Entry<Integer, String> entry : cachePacientes.entrySet()) {
            if (entry.getValue().equals(paciente)) {
                idPaciente = entry.getKey();
                break;
            }
        }
        
        if (idPaciente != null) {
            List<Servico> servicosEntrada = servicosPorDia.getOrDefault(dataSelecionada, new java.util.ArrayList<>());
            List<Servico> entregasDay = entregasPorDia.getOrDefault(dataSelecionada, new java.util.ArrayList<>());
            
            Servico servico = null;
            for (Servico s : servicosEntrada) {
                if (s.getTipoProtese().equals(tipo) && s.getIdPaciente() == idPaciente) {
                    servico = s;
                    break;
                }
            }
            
            if (servico == null) {
                for (Servico s : entregasDay) {
                    if (s.getTipoProtese().equals(tipo) && s.getIdPaciente() == idPaciente) {
                        servico = s;
                        break;
                    }
                }
            }
            
            if (servico != null) {
                JanelaServicos janelaServicos = new JanelaServicos();
                janelaServicos.carregarServico(servico);
            }
        }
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
        botao.setMargin(new Insets(6, 12, 6, 12));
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

    private JButton criarBotaoMini(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        botao.setBackground(COR_CINZA_ESCURO);
        botao.setForeground(COR_BRANCO);
        botao.setBorderPainted(false);
        botao.setFocusPainted(false);
        botao.setMargin(new Insets(3, 6, 3, 6));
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
}