package view;

import controller.RelatorioController;
import javax.swing.*;
import java.awt.*;
import java.util.Map;

/**
 * Janela de Relatórios
 * @author Laboratório de Próteses
 */
public class JanelaRelatorios extends JDialog {
    private RelatorioController relatorioController;

    public JanelaRelatorios(JFrame parent) {
        super(parent, "Relatórios", true);
        this.relatorioController = new RelatorioController();
        
        setSize(900, 700);
        setLocationRelativeTo(parent);
        criarInterface();
        exibirRelatorioConsolidado();
    }

    private void criarInterface() {
        JPanel painelPrincipal = new JPanel(new BorderLayout(10, 10));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Painel de seleção
        JPanel painelSelecao = criarPainelSelecao();
        painelPrincipal.add(painelSelecao, BorderLayout.NORTH);

        // Painel de exibição
        JPanel painelExibicao = criarPainelExibicao();
        painelPrincipal.add(painelExibicao, BorderLayout.CENTER);

        add(painelPrincipal);
    }

    private JPanel criarPainelSelecao() {
        JPanel painel = new JPanel();
        painel.setLayout(new FlowLayout(FlowLayout.LEFT));
        painel.setBorder(BorderFactory.createTitledBorder("Selecione o Relatório"));

        JButton botaoConsolidado = new JButton("Consolidado");
        botaoConsolidado.addActionListener(e -> exibirRelatorioConsolidado());

        JButton botaoAtrasados = new JButton("Atrasados");
        botaoAtrasados.addActionListener(e -> exibirRelatorioAtrasados());

        JButton botaoClientes = new JButton("Clientes");
        botaoClientes.addActionListener(e -> exibirRelatorioClientes());

        JButton botaoExportar = new JButton("Exportar");
        botaoExportar.addActionListener(e -> exportarRelatorio());

        painel.add(botaoConsolidado);
        painel.add(botaoAtrasados);
        painel.add(botaoClientes);
        painel.add(botaoExportar);

        return painel;
    }

    private JPanel criarPainelExibicao() {
        JPanel painel = new JPanel(new BorderLayout());

        JTextArea areaTexto = new JTextArea();
        areaTexto.setEditable(false);
        areaTexto.setFont(new Font("Courier New", Font.PLAIN, 12));
        areaTexto.setLineWrap(true);
        areaTexto.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(areaTexto);
        painel.add(scrollPane, BorderLayout.CENTER);

        return painel;
    }

    private void exibirRelatorioConsolidado() {
        JTextArea areaTexto = obterAreaTexto();
        if (areaTexto != null) {
            String relatorio = relatorioController.obterRelatorioConsolidadoFormatado();
            areaTexto.setText(relatorio);
            areaTexto.setCaretPosition(0);
        }
    }

    private void exibirRelatorioAtrasados() {
        JTextArea areaTexto = obterAreaTexto();
        if (areaTexto != null) {
            String relatorio = relatorioController.obterRelatorioAtrasadosFormatado();
            areaTexto.setText(relatorio);
            areaTexto.setCaretPosition(0);
        }
    }

    private void exibirRelatorioClientes() {
        JTextArea areaTexto = obterAreaTexto();
        if (areaTexto != null) {
            Map<Integer, Map<String, Object>> relatorio = relatorioController.gerarRelatorioClienteDetalhado();
            
            StringBuilder texto = new StringBuilder();
            texto.append("╔════════════════════════════════════════════════════════════╗\n");
            texto.append("║            RELATÓRIO DETALHADO DE CLIENTES                ║\n");
            texto.append("╚════════════════════════════════════════════════════════════╝\n\n");

            for (Map.Entry<Integer, Map<String, Object>> entrada : relatorio.entrySet()) {
                Map<String, Object> dados = entrada.getValue();
                texto.append("Cliente #").append(entrada.getKey()).append("\n");
                texto.append("  Nome: ").append(dados.get("nome")).append("\n");
                texto.append("  Tipo: ").append(dados.get("tipo")).append("\n");
                texto.append("  Total de Serviços: ").append(dados.get("total_servicos")).append("\n");
                texto.append("  Serviços Entregues: ").append(dados.get("servicos_entregues")).append("\n");
                texto.append("  Faturamento: R$ ").append(dados.get("faturamento")).append("\n\n");
            }

            areaTexto.setText(texto.toString());
            areaTexto.setCaretPosition(0);
        }
    }

    private void exportarRelatorio() {
        String[] opcoes = {"Consolidado", "Atrasados", "Clientes"};
        int escolha = JOptionPane.showOptionDialog(this,
            "Qual relatório deseja exportar?", "Exportar",
            JOptionPane.YES_NO_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null, opcoes, opcoes[0]);

        if (escolha >= 0) {
            if (relatorioController.exportarRelatorioConsolidado("relatorio_consolidado.csv")) {
                JOptionPane.showMessageDialog(this, "Relatório exportado com sucesso!");
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao exportar relatório");
            }
        }
    }

    private JTextArea obterAreaTexto() {
        Component[] componentes = getContentPane().getComponents();
        for (Component comp : componentes) {
            if (comp instanceof JPanel) {
                return encontrarJTextArea((JPanel) comp);
            }
        }
        return null;
    }

    private JTextArea encontrarJTextArea(Container container) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JTextArea) {
                return (JTextArea) comp;
            } else if (comp instanceof Container) {
                JTextArea resultado = encontrarJTextArea((Container) comp);
                if (resultado != null) return resultado;
            }
        }
        return null;
    }
}