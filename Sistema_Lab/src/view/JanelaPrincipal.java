package view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;


public class JanelaPrincipal extends JFrame {

    private static final Color FUNDO = new Color(248, 247, 243);
    private static final Color CARD = Color.WHITE;
    private static final Color BORDA_INTERNA = new Color(230, 230, 230);
    private static final Color SOMBRA = new Color(210, 210, 210);
    private static final Color TEXTO_TITULO = new Color(60, 60, 60);
    private static final Color TEXTO_SUB = new Color(90, 90, 90);

    public JanelaPrincipal() {
        setTitle("Laboratório de Próteses Dentárias");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setResizable(true);

        criarInterface();
        setVisible(true);
    }

    private void criarInterface() {
        Container container = getContentPane();
        container.setLayout(new BorderLayout());
        container.setBackground(FUNDO);

        JLabel titulo = new JLabel("Laboratório de próteses dentárias", JLabel.CENTER);
        titulo.setFont(new Font("Times New Roman", Font.BOLD, 34));
        titulo.setForeground(TEXTO_TITULO);
        titulo.setBorder(BorderFactory.createEmptyBorder(35, 10, 25, 10));
        container.add(titulo, BorderLayout.NORTH);

        JPanel painelCards = new JPanel(new GridLayout(2, 3, 55, 55));
        painelCards.setBackground(FUNDO);
        painelCards.setBorder(BorderFactory.createEmptyBorder(20, 80, 70, 80));

        painelCards.add(criarCard("Clientes", "Gerenciar clientes", () -> new JanelaClientes()));
        painelCards.add(criarCard("Pacientes", "Controle de pacientes", () -> new JanelaPacientes()));
        painelCards.add(criarCard("Trabalhos", "Trabalhos em andamento", () -> new JanelaServicos()));

        painelCards.add(criarCard("Calendário", "Agenda e prazos", () -> new JanelaCalendario()));
        painelCards.add(criarCard("Lucro", "Financeiro", () -> new JanelaLucros()));
        painelCards.add(criarCard("Relatórios", "Análise de dados", () -> new JanelaRelatorios()));

        container.add(painelCards, BorderLayout.CENTER);
    }

    private JPanel criarCard(String titulo, String subtitulo, Runnable acao) {

        JPanel sombra = new JPanel(new BorderLayout());
        sombra.setBackground(SOMBRA);
        sombra.setBorder(new EmptyBorder(0, 0, 12, 0));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        card.setBorder(new CompoundBorder(
                new LineBorder(BORDA_INTERNA, 1),
                new EmptyBorder(25, 20, 40, 20)
        ));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(TEXTO_TITULO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(TEXTO_SUB);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(lblTitulo);
        card.add(Box.createVerticalStrut(8));
        card.add(lblSub);
        card.add(Box.createVerticalGlue());

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                acao.run();
            }

            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(252, 252, 252));
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(CARD);
            }
        });

        sombra.add(card, BorderLayout.CENTER);
        return sombra;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(JanelaPrincipal::new);
    }
}
