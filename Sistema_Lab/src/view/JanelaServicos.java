package view;

import controller.ServicoController;
import model.Servico;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Janela de Serviços
 * @author Laboratório de Próteses
 */
public class JanelaServicos extends JDialog {
    private ServicoController servicoController;
    private JTable tabelaServicos;
    private DefaultTableModel modeloTabela;

    public JanelaServicos(JFrame parent) {
        super(parent, "Serviços", true);
        this.servicoController = new ServicoController();
        
        setSize(1200, 600);
        setLocationRelativeTo(parent);
        criarInterface();
        carregarDados();
    }

    private void criarInterface() {
        JPanel painelPrincipal = new JPanel(new BorderLayout(10, 10));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Painel de botões
        JPanel painelBotoes = criarPainelBotoes();
        painelPrincipal.add(painelBotoes, BorderLayout.NORTH);

        // Tabela de serviços
        JPanel painelTabela = criarPainelTabela();
        painelPrincipal.add(painelTabela, BorderLayout.CENTER);

        // Painel de resumo
        JPanel painelResumo = criarPainelResumo();
        painelPrincipal.add(painelResumo, BorderLayout.SOUTH);

        add(painelPrincipal);
    }

    private JPanel criarPainelBotoes() {
        JPanel painel = new JPanel();
        painel.setLayout(new FlowLayout(FlowLayout.LEFT));

        JButton botaoNovo = new JButton("Novo Serviço");
        botaoNovo.addActionListener(e -> abrirTelaNovoServico());

        JButton botaoEditar = new JButton("Editar");
        botaoEditar.addActionListener(e -> editarServico());

        JButton botaoRefresh = new JButton("Atualizar");
        botaoRefresh.addActionListener(e -> carregarDados());

        JButton botaoDetalhes = new JButton("Detalhes");
        botaoDetalhes.addActionListener(e -> mostrarDetalhesServico());

        painel.add(botaoNovo);
        painel.add(botaoEditar);
        painel.add(botaoRefresh);
        painel.add(botaoDetalhes);

        return painel;
    }

    private JPanel criarPainelTabela() {
        JPanel painel = new JPanel(new BorderLayout());

        modeloTabela = new DefaultTableModel(
            new String[]{"ID", "Tipo", "Material", "Status", "Data Entrada", "Data Prevista", "Valor"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaServicos = new JTable(modeloTabela);
        tabelaServicos.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tabelaServicos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(tabelaServicos);
        painel.add(scrollPane, BorderLayout.CENTER);

        return painel;
    }

    private JPanel criarPainelResumo() {
        JPanel painel = new JPanel();
        painel.setLayout(new FlowLayout(FlowLayout.LEFT));
        painel.setBorder(BorderFactory.createTitledBorder("Resumo"));

        int total = servicoController.obterTotalServicos();
        int entregues = servicoController.obterTotalServicosStatus("Entregue");
        int andamento = servicoController.obterTotalServicosStatus("Em producao");

        painel.add(new JLabel("Total: " + total + " | Entregues: " + entregues + " | Em Andamento: " + andamento));

        return painel;
    }

    private void carregarDados() {
        modeloTabela.setRowCount(0);
        List<Servico> servicos = servicoController.listarTodosServicos();

        for (Servico servico : servicos) {
            modeloTabela.addRow(new Object[]{
                servico.getId(),
                servico.getTipoProtese(),
                servico.getMaterial() != null ? servico.getMaterial() : "N/A",
                servico.getStatus(),
                servico.getDataEntrada(),
                servico.getDataPrevistaSaida(),
                "R$ " + servico.getValorServico()
            });
        }
    }

    private void abrirTelaNovoServico() {
        JDialog dialog = new JDialog(this, "Novo Serviço", true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);
        dialog.add(new JLabel("Formulário em desenvolvimento"));
        dialog.setVisible(true);
    }

    private void editarServico() {
        int linha = tabelaServicos.getSelectedRow();
        if (linha >= 0) {
            JOptionPane.showMessageDialog(this, "Edição em desenvolvimento");
        } else {
            JOptionPane.showMessageDialog(this, "Selecione um serviço");
        }
    }

    private void mostrarDetalhesServico() {
        int linha = tabelaServicos.getSelectedRow();
        if (linha >= 0) {
            int idServico = (Integer) modeloTabela.getValueAt(linha, 0);
            Servico servico = servicoController.obterServico(idServico);
            
            if (servico != null) {
                StringBuilder detalhes = new StringBuilder();
                detalhes.append("ID: ").append(servico.getId()).append("\n");
                detalhes.append("Tipo: ").append(servico.getTipoProtese()).append("\n");
                detalhes.append("Material: ").append(servico.getMaterial() != null ? servico.getMaterial() : "N/A").append("\n");
                detalhes.append("Status: ").append(servico.getStatus()).append("\n");
                detalhes.append("Data Entrada: ").append(servico.getDataEntrada()).append("\n");
                detalhes.append("Data Prevista: ").append(servico.getDataPrevistaSaida()).append("\n");
                detalhes.append("Valor: R$ ").append(servico.getValorServico()).append("\n");
                detalhes.append("Valor Pago: R$ ").append(servico.getValorPago()).append("\n");
                
                JOptionPane.showMessageDialog(this, detalhes.toString(), "Detalhes do Serviço", JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selecione um serviço");
        }
    }
}