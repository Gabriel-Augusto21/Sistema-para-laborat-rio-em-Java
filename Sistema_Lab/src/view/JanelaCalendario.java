package view;

import controller.CalendarioController;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;

/**
 * Janela de Calendário e Agenda
 * @author Laboratório de Próteses
 */
public class JanelaCalendario extends JDialog {
    private CalendarioController calendarioController;
    private YearMonth mesAtual;
    private JLabel labelMes;
    private JPanel painelDias;

    public JanelaCalendario(JFrame parent) {
        super(parent, "Calendário - Agenda de Entregas", true);
        this.calendarioController = new CalendarioController();
        this.mesAtual = YearMonth.now();
        
        setSize(1000, 700);
        setLocationRelativeTo(parent);
        criarInterface();
    }

    private void criarInterface() {
        JPanel painelPrincipal = new JPanel(new BorderLayout(10, 10));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Painel de navegação
        JPanel painelNavegacao = criarPainelNavegacao();
        painelPrincipal.add(painelNavegacao, BorderLayout.NORTH);

        // Painel do calendário
        painelDias = new JPanel(new GridLayout(6, 7, 5, 5));
        JScrollPane scrollPane = new JScrollPane(painelDias);
        painelPrincipal.add(scrollPane, BorderLayout.CENTER);

        // Painel de informações
        JPanel painelInfo = criarPainelInfo();
        painelPrincipal.add(painelInfo, BorderLayout.SOUTH);

        add(painelPrincipal);
        
        atualizarCalendario();
    }

    private JPanel criarPainelNavegacao() {
        JPanel painel = new JPanel();
        painel.setLayout(new BorderLayout());

        JButton botaoAnterior = new JButton("< Anterior");
        botaoAnterior.addActionListener(e -> {
            mesAtual = mesAtual.minusMonths(1);
            atualizarCalendario();
        });

        JButton botaoProximo = new JButton("Próximo >");
        botaoProximo.addActionListener(e -> {
            mesAtual = mesAtual.plusMonths(1);
            atualizarCalendario();
        });

        labelMes = new JLabel();
        labelMes.setHorizontalAlignment(JLabel.CENTER);
        labelMes.setFont(new Font("Arial", Font.BOLD, 18));

        JButton botaoHoje = new JButton("Hoje");
        botaoHoje.addActionListener(e -> {
            mesAtual = YearMonth.now();
            atualizarCalendario();
        });

        painel.add(botaoAnterior, BorderLayout.WEST);
        painel.add(labelMes, BorderLayout.CENTER);
        painel.add(botaoProximo, BorderLayout.EAST);
        painel.add(botaoHoje, BorderLayout.SOUTH);

        return painel;
    }

    private JPanel criarPainelInfo() {
        JPanel painel = new JPanel();
        painel.setLayout(new FlowLayout(FlowLayout.LEFT));
        painel.setBorder(BorderFactory.createTitledBorder("Resumo"));

        int agendados = calendarioController.obterTotalAgendados();
        int atrasados = calendarioController.obterTotalAtrasados();

        painel.add(new JLabel("Agendados: " + agendados + " | Atrasados: " + atrasados));

        return painel;
    }

    private void atualizarCalendario() {
        painelDias.removeAll();
        
        labelMes.setText(mesAtual.toString());

        // Adicionar cabeçalhos dos dias da semana
        String[] diasSemana = {"Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sab"};
        for (String dia : diasSemana) {
            JLabel label = new JLabel(dia);
            label.setHorizontalAlignment(JLabel.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 12));
            label.setForeground(Color.BLUE);
            painelDias.add(label);
        }

        // Calcular primeiro dia do mês
        LocalDate primeiroDia = mesAtual.atDay(1);
        int diaSemana = primeiroDia.getDayOfWeek().getValue() % 7;
        
        // Adicionar dias vazios no início
        for (int i = 0; i < diaSemana; i++) {
            painelDias.add(new JLabel());
        }

        // Adicionar dias do mês
        LocalDate dataAtual = primeiroDia;
        while (dataAtual.getYear() == mesAtual.getYear() && dataAtual.getMonthValue() == mesAtual.getMonthValue()) {
            JButton btnDia = criarBotaoDia(dataAtual);
            painelDias.add(btnDia);
            dataAtual = dataAtual.plusDays(1);
        }

        painelDias.revalidate();
        painelDias.repaint();
    }

    private JButton criarBotaoDia(LocalDate data) {
        JButton btn = new JButton(String.valueOf(data.getDayOfMonth()));
        btn.setFocusPainted(false);

        List<Map<String, Object>> servicos = calendarioController.obterAgendaDoDia(data);
        
        if (!servicos.isEmpty()) {
            btn.setBackground(new Color(200, 255, 200));
            btn.setOpaque(true);
            btn.setToolTipText(servicos.size() + " entregas previstas");
        }

        if (data.equals(LocalDate.now())) {
            btn.setBackground(new Color(255, 200, 200));
            btn.setOpaque(true);
        }

        btn.addActionListener(e -> mostrarAgendaDoDia(data));
        
        return btn;
    }

    private void mostrarAgendaDoDia(LocalDate data) {
        List<Map<String, Object>> servicos = calendarioController.obterAgendaDoDia(data);
        
        StringBuilder texto = new StringBuilder();
        texto.append("Agenda do dia: ").append(data).append("\n");
        texto.append("Total de entregas: ").append(servicos.size()).append("\n\n");

        for (Map<String, Object> servico : servicos) {
            texto.append("Serviço #").append(servico.get("id")).append("\n");
            texto.append("  Tipo: ").append(servico.get("tipo_protese")).append("\n");
            texto.append("  Status: ").append(servico.get("status")).append("\n");
            texto.append("  Valor: R$ ").append(servico.get("valor_servico")).append("\n\n");
        }

        JTextArea area = new JTextArea(texto.toString());
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(area);
        JOptionPane.showMessageDialog(this, scrollPane, "Agenda do Dia", JOptionPane.INFORMATION_MESSAGE);
    }
}