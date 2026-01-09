package view;

import controller.PacienteController;
import model.Paciente;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class JanelaPacientes extends JDialog {
    private PacienteController pacienteController;
    private JTable tabelaPacientes;
    private DefaultTableModel modeloTabela;

    public JanelaPacientes(JFrame parent) {
        super(parent, "Pacientes", true);
        
        try {
            this.pacienteController = new PacienteController();
        } catch (Exception e) {
            System.err.println("Erro ao inicializar controller: " + e.getMessage());
            this.pacienteController = null;
        }
        
        setSize(1000, 600);
        setLocationRelativeTo(parent);
        criarInterface();
        
        if (pacienteController != null) {
            carregarDados();
        }
    }

    private void criarInterface() {
        JPanel painelPrincipal = new JPanel(new BorderLayout(10, 10));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel painelBotoes = criarPainelBotoes();
        painelPrincipal.add(painelBotoes, BorderLayout.NORTH);

        JPanel painelTabela = criarPainelTabela();
        painelPrincipal.add(painelTabela, BorderLayout.CENTER);

        add(painelPrincipal);
    }

    private JPanel criarPainelBotoes() {
        JPanel painel = new JPanel();
        painel.setLayout(new FlowLayout(FlowLayout.LEFT));

        JButton botaoNovo = new JButton("Novo Paciente");
        botaoNovo.addActionListener(e -> abrirTelaNovoPaciente());

        JButton botaoEditar = new JButton("Editar");
        botaoEditar.addActionListener(e -> editarPaciente());

        JButton botaoRefresh = new JButton("Atualizar");
        botaoRefresh.addActionListener(e -> carregarDados());

        JButton botaoBuscar = new JButton("Buscar");
        botaoBuscar.addActionListener(e -> buscarPaciente());

        painel.add(botaoNovo);
        painel.add(botaoEditar);
        painel.add(botaoRefresh);
        painel.add(botaoBuscar);

        return painel;
    }

    private JPanel criarPainelTabela() {
        JPanel painel = new JPanel(new BorderLayout());

        modeloTabela = new DefaultTableModel(
            new String[]{"ID", "Nome", "CPF", "Telefone", "Email", "Data Nascimento"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaPacientes = new JTable(modeloTabela);
        tabelaPacientes.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tabelaPacientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(tabelaPacientes);
        painel.add(scrollPane, BorderLayout.CENTER);

        return painel;
    }

    private void carregarDados() {
        if (pacienteController == null) {
            JOptionPane.showMessageDialog(this, "Erro ao conectar ao banco de dados");
            return;
        }
        
        try {
            modeloTabela.setRowCount(0);
            List<Paciente> pacientes = pacienteController.listarTodosPacientes();
            
            if (pacientes == null || pacientes.isEmpty()) {
                return;
            }

            for (Paciente paciente : pacientes) {
                if (paciente != null) {
                    modeloTabela.addRow(new Object[]{
                        paciente.getId(),
                        paciente.getNome() != null ? paciente.getNome() : "",
                        paciente.getCpf() != null ? paciente.getCpf() : "",
                        paciente.getTelefone() != null ? paciente.getTelefone() : "N/A",
                        paciente.getEmail() != null ? paciente.getEmail() : "N/A",
                        paciente.getDataNascimento() != null ? paciente.getDataNascimento() : "N/A"
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao carregar dados: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Erro ao carregar pacientes");
        }
    }

    private void abrirTelaNovoPaciente() {
        if (pacienteController == null) {
            JOptionPane.showMessageDialog(this, "Sistema não inicializado");
            return;
        }
        
        JDialog dialog = new JDialog(this, "Novo Paciente", true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        painel.add(new JLabel("Nome:"));
        JTextField txtNome = new JTextField(20);
        painel.add(txtNome);
        
        painel.add(new JLabel("CPF (11 dígitos):"));
        JTextField txtCpf = new JTextField(20);
        painel.add(txtCpf);
        
        painel.add(new JLabel("Telefone:"));
        JTextField txtTelefone = new JTextField(20);
        painel.add(txtTelefone);
        
        painel.add(new JLabel("Email:"));
        JTextField txtEmail = new JTextField(20);
        painel.add(txtEmail);
        
        painel.add(new JLabel("Data de Nascimento (YYYY-MM-DD):"));
        JTextField txtDataNascimento = new JTextField(20);
        painel.add(txtDataNascimento);
        
        JButton btnSalvar = new JButton("Salvar");
        btnSalvar.addActionListener(e -> {
            try {
                if (txtNome.getText().trim().isEmpty() || txtCpf.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Nome e CPF são obrigatórios");
                    return;
                }
                
                Paciente paciente = new Paciente();
                paciente.setNome(txtNome.getText());
                paciente.setCpf(txtCpf.getText());
                paciente.setTelefone(txtTelefone.getText());
                paciente.setEmail(txtEmail.getText());
                
                if (!txtDataNascimento.getText().trim().isEmpty()) {
                    try {
                        paciente.setDataNascimento(LocalDate.parse(txtDataNascimento.getText()));
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog, "Formato de data inválido (use YYYY-MM-DD)");
                        return;
                    }
                }
                
                int id = pacienteController.criarPaciente(paciente);
                if (id > 0) {
                    JOptionPane.showMessageDialog(dialog, "Paciente criado com sucesso!");
                    carregarDados();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Erro ao criar paciente");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Erro: " + ex.getMessage());
            }
        });
        
        painel.add(btnSalvar);
        dialog.add(painel);
        dialog.setVisible(true);
    }

    private void editarPaciente() {
        int linha = tabelaPacientes.getSelectedRow();
        if (linha >= 0) {
            JOptionPane.showMessageDialog(this, "Edição em desenvolvimento");
        } else {
            JOptionPane.showMessageDialog(this, "Selecione um paciente para editar");
        }
    }

    private void buscarPaciente() {
        if (pacienteController == null) {
            JOptionPane.showMessageDialog(this, "Sistema não inicializado");
            return;
        }
        
        String nome = JOptionPane.showInputDialog(this, "Digite o nome do paciente:");
        
        if (nome != null && !nome.trim().isEmpty()) {
            try {
                modeloTabela.setRowCount(0);
                List<Paciente> pacientes = pacienteController.buscarPacientesPorNome(nome);
                
                if (pacientes == null || pacientes.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Nenhum paciente encontrado");
                    return;
                }

                for (Paciente paciente : pacientes) {
                    if (paciente != null) {
                        modeloTabela.addRow(new Object[]{
                            paciente.getId(),
                            paciente.getNome() != null ? paciente.getNome() : "",
                            paciente.getCpf() != null ? paciente.getCpf() : "",
                            paciente.getTelefone() != null ? paciente.getTelefone() : "N/A",
                            paciente.getEmail() != null ? paciente.getEmail() : "N/A",
                            paciente.getDataNascimento() != null ? paciente.getDataNascimento() : "N/A"
                        });
                    }
                }
            } catch (Exception e) {
                System.err.println("Erro ao buscar: " + e.getMessage());
                JOptionPane.showMessageDialog(this, "Erro ao buscar pacientes");
            }
        }
    }
}