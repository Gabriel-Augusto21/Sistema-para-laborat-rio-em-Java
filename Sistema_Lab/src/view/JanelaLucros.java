package view;

import controller.ServicoController;
import model.Servico;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


public class JanelaLucros extends JFrame {
    private ServicoController servicoCtrl;
    
    private static final Color COR_FUNDO_GERAL = new Color(245, 245, 245);
    private static final Color COR_CINZA_ESCURO = new Color(90, 90, 90);
    private static final Color COR_CINZA_MEDIO = new Color(180, 180, 180);
    private static final Color COR_BRANCO = Color.WHITE;
    private static final Color COR_TEXTO = new Color(50, 50, 50);
    private static final Color COR_VERDE = new Color(76, 175, 80);

    public JanelaLucros() {
        setTitle("Financeiro - Lucros");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        try {
            servicoCtrl = new ServicoController();
            configurarInterface();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao inicializar: " + e.getMessage());
        }
        
        setVisible(true);
    }

    private void configurarInterface() {
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(COR_FUNDO_GERAL);

        JPanel painelFiltros = criarPainelFiltros();
        add(painelFiltros, BorderLayout.NORTH);

        JPanel painelEstatisticas = criarPainelEstatisticas();
        add(painelEstatisticas, BorderLayout.CENTER);

        JPanel painelBotoes = criarPainelBotoes();
        add(painelBotoes, BorderLayout.SOUTH);
    }

    private JPanel criarPainelFiltros() {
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
        gbc.weightx = 0.25;
        painel.add(criarLabel("DATA INICIAL"), gbc);
        
        gbc.gridx = 1;
        JTextField txtDataInicial = new JTextField();
        estilizarCampo(txtDataInicial);
        txtDataInicial.setText(LocalDate.now().minusMonths(1).toString());
        painel.add(txtDataInicial, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.25;
        painel.add(criarLabel("DATA FINAL"), gbc);
        
        gbc.gridx = 3;
        JTextField txtDataFinal = new JTextField();
        estilizarCampo(txtDataFinal);
        txtDataFinal.setText(LocalDate.now().toString());
        painel.add(txtDataFinal, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0.25;
        JButton btnPesquisar = criarBotao("Pesquisar");
        btnPesquisar.addActionListener(e -> JOptionPane.showMessageDialog(this, "Filtro aplicado"));
        painel.add(btnPesquisar, gbc);

        return painel;
    }

    private JPanel criarPainelEstatisticas() {
        JPanel painel = new JPanel();
        painel.setLayout(new GridLayout(2, 3, 20, 20));
        painel.setBackground(COR_FUNDO_GERAL);
        painel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        List<Servico> servicos = servicoCtrl.listarTodos();
        
        BigDecimal totalEntradas = BigDecimal.ZERO;
        BigDecimal totalConcluidos = BigDecimal.ZERO;
        BigDecimal totalPendentes = BigDecimal.ZERO;
        int qtdServicos = servicos.size();
        int qtdConcluidos = 0;
        int qtdPendentes = 0;

        for (Servico s : servicos) {
            if (s != null) {
                totalEntradas = totalEntradas.add(s.getValorServico());
                
                if ("Entregue".equalsIgnoreCase(s.getStatus()) || "Finalizado".equalsIgnoreCase(s.getStatus())) {
                    totalConcluidos = totalConcluidos.add(s.getValorServico());
                    qtdConcluidos++;
                } else {
                    totalPendentes = totalPendentes.add(s.getValorServico());
                    qtdPendentes++;
                }
            }
        }

        painel.add(criarCard("TOTAL DE RECEITA", "R$ " + String.format("%.2f", totalEntradas), new Color(33, 150, 243)));
        painel.add(criarCard("RECEITA CONCLUÍDA", "R$ " + String.format("%.2f", totalConcluidos), COR_VERDE));
        painel.add(criarCard("RECEITA PENDENTE", "R$ " + String.format("%.2f", totalPendentes), new Color(255, 152, 0)));
        
        painel.add(criarCard("TOTAL DE SERVIÇOS", String.valueOf(qtdServicos), new Color(156, 39, 176)));
        painel.add(criarCard("SERVIÇOS CONCLUÍDOS", String.valueOf(qtdConcluidos), COR_VERDE));
        painel.add(criarCard("SERVIÇOS PENDENTES", String.valueOf(qtdPendentes), new Color(255, 152, 0)));

        return painel;
    }

    private JPanel criarCard(String titulo, String valor, Color cor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(COR_BRANCO);
        card.setBorder(BorderFactory.createLineBorder(COR_CINZA_MEDIO, 1));

        JPanel barraCorTopo = new JPanel();
        barraCorTopo.setBackground(cor);
        barraCorTopo.setPreferredSize(new Dimension(0, 5));
        card.add(barraCorTopo);

        JPanel conteudo = new JPanel();
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
        conteudo.setBackground(COR_BRANCO);
        conteudo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitulo.setForeground(COR_CINZA_ESCURO);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(lblTitulo);

        conteudo.add(Box.createVerticalStrut(10));

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValor.setForeground(cor);
        lblValor.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(lblValor);

        card.add(conteudo);

        return card;
    }

    private JPanel criarPainelBotoes() {
        JPanel painel = new JPanel();
        painel.setBackground(COR_BRANCO);
        painel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COR_CINZA_MEDIO));
        painel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 12));

        JButton btnExportar = criarBotao("Exportar");
        btnExportar.addActionListener(e -> JOptionPane.showMessageDialog(this, "Dados exportados"));
        painel.add(btnExportar);

        JButton btnImprimir = criarBotao("Imprimir");
        btnImprimir.addActionListener(e -> JOptionPane.showMessageDialog(this, "Enviado para impressora"));
        painel.add(btnImprimir);

        JButton btnAtualizar = criarBotao("Atualizar");
        btnAtualizar.addActionListener(e -> {
            JPanel painelEstatisticas = (JPanel) getContentPane().getComponent(1);
            painelEstatisticas.removeAll();
            painelEstatisticas.add(criarPainelEstatisticas());
            painelEstatisticas.revalidate();
            painelEstatisticas.repaint();
        });
        painel.add(btnAtualizar);

        JButton btnFechar = criarBotao("Fechar");
        btnFechar.addActionListener(e -> dispose());
        painel.add(btnFechar);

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
}