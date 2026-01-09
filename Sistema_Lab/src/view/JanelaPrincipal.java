package view;

import controller.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class JanelaPrincipal extends JFrame {

    // Paleta refinada: Estilo Dashboard Moderno
    private static final Color COR_FUNDO = new Color(240, 242, 245);
    private static final Color COR_HEADER = Color.WHITE;
    private static final Color COR_CARD = Color.WHITE;
    private static final Color COR_BORDA = new Color(225, 228, 232);
    private static final Color COR_TEXTO = new Color(33, 37, 41);
    private static final Color COR_TEXTO_SECUNDARIO = new Color(108, 117, 125);
    private static final Color COR_DESTAQUE = new Color(13, 110, 253); // Azul moderno
    private static final Color COR_SUCESSO = new Color(40, 167, 69);

    private JLabel statusLabel;
    private JLabel horaLabel;

    // Seus controllers originais preservados
    private ClienteController clienteController;
    private PacienteController pacienteController;
    private ServicoController servicoController;
    private CalendarioController calendarioController;
    private LucroController lucroController;
    private RelatorioController relatorioController;

    public JanelaPrincipal() {
        // Look and feel do sistema para evitar bordas datadas do Nimbus
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        configurarFontesGlobais();

        setTitle("LabManager Pro - Gestão Laboratorial");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 750);
        setLocationRelativeTo(null);
        
        inicializarControllers();
        criarInterface();
        iniciarTimer();
    }

    private void configurarFontesGlobais() {
        Font uiFont = new Font("Segoe UI", Font.PLAIN, 14);
        UIManager.put("Label.font", uiFont);
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
        UIManager.put("MenuBar.background", COR_HEADER);
        UIManager.put("MenuBar.border", BorderFactory.createMatteBorder(0, 0, 1, 0, COR_BORDA));
    }

    private void inicializarControllers() {
        try {
            // Lógica original preservada
            clienteController = new ClienteController();
            pacienteController = new PacienteController();
            servicoController = new ServicoController();
            calendarioController = new CalendarioController();
            lucroController = new LucroController();
            relatorioController = new RelatorioController();

            statusLabel = new JLabel("  ● Sistema Online");
            statusLabel.setForeground(COR_SUCESSO);
        } catch (Exception e) {
            statusLabel = new JLabel("  ● Erro de Conexão");
            statusLabel.setForeground(Color.RED);
        }
    }

    private void criarInterface() {
        // Painel base com BorderLayout
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(COR_FUNDO);
        setContentPane(contentPane);

        // Header - Título e Saudação
        contentPane.add(criarPainelBoasVindas(), BorderLayout.NORTH);

        // Centro - Grid de Acesso Rápido com Margens Largas (Design Clean)
        JPanel painelCentral = new JPanel(new BorderLayout());
        painelCentral.setOpaque(false);
        painelCentral.setBorder(new EmptyBorder(30, 50, 30, 50));
        painelCentral.add(criarPainelAcessoRapido(), BorderLayout.CENTER);
        
        contentPane.add(painelCentral, BorderLayout.CENTER);
        contentPane.add(criarPainelStatus(), BorderLayout.SOUTH);

        criarBarraMenus();
    }

    private JPanel criarPainelBoasVindas() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(COR_HEADER);
        painel.setPreferredSize(new Dimension(0, 100));
        painel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COR_BORDA));

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 5));
        textos.setOpaque(false);
        textos.setBorder(new EmptyBorder(20, 50, 20, 20));

        JLabel titulo = new JLabel("Laboratório de Próteses");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(COR_TEXTO);

        JLabel subtitulo = new JLabel("Bem-vindo ao seu painel de controle operacional.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitulo.setForeground(COR_TEXTO_SECUNDARIO);

        textos.add(titulo);
        textos.add(subtitulo);
        painel.add(textos, BorderLayout.WEST);

        return painel;
    }

    private JPanel criarPainelAcessoRapido() {
        // Grid 2x3 com espaçamento generoso
        JPanel grid = new JPanel(new GridLayout(2, 3, 25, 25));
        grid.setOpaque(false);

        grid.add(criarBotaoAcesso("Clientes", "👥", () -> new JanelaClientes(this).setVisible(true)));
        grid.add(criarBotaoAcesso("Pacientes", "🧑", () -> new JanelaPacientes(this).setVisible(true)));
        grid.add(criarBotaoAcesso("Serviços", "📋", () -> new JanelaServicos(this).setVisible(true)));
        grid.add(criarBotaoAcesso("Calendário", "📅", () -> new JanelaCalendario(this).setVisible(true)));
        grid.add(criarBotaoAcesso("Lucros", "💰", () -> new JanelaLucros(this).setVisible(true)));
        grid.add(criarBotaoAcesso("Relatórios", "📊", () -> new JanelaRelatorios(this).setVisible(true)));

        return grid;
    }

    private JButton criarBotaoAcesso(String titulo, String icone, Runnable acao) {
        JButton btn = new JButton();
        btn.setLayout(new BorderLayout());
        btn.setBackground(COR_CARD);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Border: Linha sutil externa e padding interno
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COR_BORDA, 1),
                new EmptyBorder(25, 20, 25, 20)
        ));

        JLabel lblIcone = new JLabel(icone, SwingConstants.CENTER);
        lblIcone.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        
        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(COR_TEXTO);
        lblTitulo.setBorder(new EmptyBorder(10, 0, 0, 0));

        btn.add(lblIcone, BorderLayout.CENTER);
        btn.add(lblTitulo, BorderLayout.SOUTH);

        // Efeito Moderno de Hover
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(250, 251, 253));
                btn.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(COR_DESTAQUE, 1),
                        new EmptyBorder(25, 20, 25, 20)
                ));
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(COR_CARD);
                btn.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(COR_BORDA, 1),
                        new EmptyBorder(25, 20, 25, 20)
                ));
            }
        });

        btn.addActionListener(e -> acao.run());
        return btn;
    }

    private JPanel criarPainelStatus() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setPreferredSize(new Dimension(0, 40));
        painel.setBackground(COR_HEADER);
        painel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COR_BORDA));

        statusLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        
        horaLabel = new JLabel();
        horaLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        horaLabel.setForeground(COR_TEXTO);
        horaLabel.setBorder(new EmptyBorder(0, 0, 0, 20));

        painel.add(statusLabel, BorderLayout.WEST);
        painel.add(horaLabel, BorderLayout.EAST);

        return painel;
    }

    // Mantendo toda a sua estrutura de menus original
    private void criarBarraMenus() {
        JMenuBar barraMenus = new JMenuBar();
        
        JMenu menuClientes = new JMenu("Clientes");
        menuClientes.add(criarItemMenu("Novo Cliente", () -> new JanelaClientes(this).setVisible(true)));
        menuClientes.add(criarItemMenu("Listar Clientes", () -> new JanelaClientes(this).setVisible(true)));
        menuClientes.addSeparator();
        menuClientes.add(criarItemMenu("Sair", this::sairAplicacao));

        JMenu menuPacientes = new JMenu("Pacientes");
        menuPacientes.add(criarItemMenu("Novo Paciente", () -> new JanelaPacientes(this).setVisible(true)));
        menuPacientes.add(criarItemMenu("Listar Pacientes", () -> new JanelaPacientes(this).setVisible(true)));

        JMenu menuServicos = new JMenu("Serviços");
        menuServicos.add(criarItemMenu("Novo Serviço", () -> new JanelaServicos(this).setVisible(true)));
        menuServicos.add(criarItemMenu("Listar Serviços", () -> new JanelaServicos(this).setVisible(true)));

        barraMenus.add(menuClientes);
        barraMenus.add(menuPacientes);
        barraMenus.add(menuServicos);
        barraMenus.add(new JMenu("Calendário")).add(criarItemMenu("Agenda", () -> new JanelaCalendario(this).setVisible(true)));
        barraMenus.add(new JMenu("Lucros")).add(criarItemMenu("Dashboard", () -> new JanelaLucros(this).setVisible(true)));
        barraMenus.add(new JMenu("Relatórios")).add(criarItemMenu("Relatório Consolidado", () -> new JanelaRelatorios(this).setVisible(true)));
        
        setJMenuBar(barraMenus);
    }

    private JMenuItem criarItemMenu(String nome, Runnable acao) {
        JMenuItem item = new JMenuItem(nome);
        item.addActionListener(e -> acao.run());
        return item;
    }

    private void abrirSobre() {
        JOptionPane.showMessageDialog(this, "LabManager Pro\nVersão 2.0", "Sobre", JOptionPane.INFORMATION_MESSAGE);
    }

    private void sairAplicacao() {
        if (JOptionPane.showConfirmDialog(this, "Deseja sair?", "Confirmação", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    private void iniciarTimer() {
        new Timer(1000, e -> atualizarHora()).start();
    }

    private void atualizarHora() {
        horaLabel.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }
}