package view;

import controller.LucroController;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Janela de Lucros e Faturamento
 * @author Laboratório de Próteses
 */
public class JanelaLucros extends JDialog {
    private LucroController lucroController;

    public JanelaLucros(JFrame parent) {
        super(parent, "Lucros e Faturamento", true);
        this.lucroController = new LucroController();
        
        setSize(800, 600);
        setLocationRelativeTo(parent);
        criarInterface();
    }

    private void criarInterface() {
        JPanel painelPrincipal = new JPanel();
        painelPrincipal.setLayout(new BoxLayout(painelPrincipal, BoxLayout.Y_AXIS));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Painel de lucro total
        JPanel painelTotal = criarPainelLucroTotal();
        painelPrincipal.add(painelTotal);
        painelPrincipal.add(Box.createVerticalStrut(20));

        // Painel de lucro diário
        JPanel painelDiario = criarPainelLucroDiario();
        painelPrincipal.add(painelDiario);
        painelPrincipal.add(Box.createVerticalStrut(20));

        // Painel de lucro mensal
        JPanel painelMensal = criarPainelLucroMensal();
        painelPrincipal.add(painelMensal);
        painelPrincipal.add(Box.createVerticalStrut(20));

        // Painel de ações
        JPanel painelAcoes = criarPainelAcoes();
        painelPrincipal.add(painelAcoes);

        JScrollPane scrollPane = new JScrollPane(painelPrincipal);
        add(scrollPane);
    }

    private JPanel criarPainelLucroTotal() {
        JPanel painel = new JPanel();
        painel.setLayout(new BorderLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Lucro Total"));
        painel.setPreferredSize(new Dimension(0, 80));
        painel.setBackground(new Color(230, 245, 230));

        BigDecimal total = lucroController.obterLucroTotal();
        JLabel label = new JLabel("R$ " + String.format("%.2f", total));
        label.setFont(new Font("Arial", Font.BOLD, 32));
        label.setForeground(new Color(0, 150, 0));
        label.setHorizontalAlignment(JLabel.CENTER);

        painel.add(label, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelLucroDiario() {
        JPanel painel = new JPanel();
        painel.setLayout(new BorderLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Lucro do Dia"));
        painel.setPreferredSize(new Dimension(0, 80));
        painel.setBackground(new Color(245, 245, 230));

        BigDecimal hoje = lucroController.obterLucroHoje();
        JLabel label = new JLabel("R$ " + String.format("%.2f", hoje));
        label.setFont(new Font("Arial", Font.BOLD, 24));
        label.setForeground(new Color(200, 150, 0));
        label.setHorizontalAlignment(JLabel.CENTER);

        painel.add(label, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelLucroMensal() {
        JPanel painel = new JPanel();
        painel.setLayout(new BorderLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Lucro do Mês"));
        painel.setPreferredSize(new Dimension(0, 80));
        painel.setBackground(new Color(230, 240, 250));

        BigDecimal mes = lucroController.obterLucroMesAtual();
        JLabel label = new JLabel("R$ " + String.format("%.2f", mes));
        label.setFont(new Font("Arial", Font.BOLD, 24));
        label.setForeground(new Color(0, 100, 200));
        label.setHorizontalAlignment(JLabel.CENTER);

        painel.add(label, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarPainelAcoes() {
        JPanel painel = new JPanel();
        painel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));

        JButton botaoAtualizar = new JButton("Atualizar");
        botaoAtualizar.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Dashboard atualizado!");
        });

        JButton botaoExportar = new JButton("Exportar CSV");
        botaoExportar.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Exportação em desenvolvimento");
        });

        JButton botaoPeriodo = new JButton("Ver Período");
        botaoPeriodo.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Seletor de período em desenvolvimento");
        });

        painel.add(botaoAtualizar);
        painel.add(botaoExportar);
        painel.add(botaoPeriodo);

        return painel;
    }
}