package view;

import controller.ServicoController;
import controller.ClienteController;
import controller.PacienteController;
import model.Servico;
import model.Cliente;
import model.Paciente;
import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class JanelaRelatorios extends JFrame {
    
    private ServicoController servicoCtrl;
    private ClienteController clienteCtrl;
    private PacienteController pacienteCtrl;
    
    private JTextArea areaRelatorio;
    private JComboBox<String> cmbTipoRelatorio;
    private JComboBox<String> cmbDentista;
    private JComboBox<String> cmbPaciente;
    private JComboBox<String> cmbLaboratorio;
    private JComboBox<String> cmbStatus;
    
    private JSpinner spinnerDataInicio;
    private JSpinner spinnerDataFim;
    
    private JLabel lblDentista;
    private JLabel lblLaboratorio;
    private JLabel lblPaciente;
    private JLabel lblStatus;
    
    private Map<String, Integer> mapDentistas = new HashMap<>();
    private Map<String, Integer> mapPacientes = new HashMap<>();
    private Map<String, Integer> mapLaboratorios = new HashMap<>();
    
    private static final Color COR_FUNDO_GERAL = new Color(245, 245, 245);
    private static final Color COR_CINZA_ESCURO = new Color(90, 90, 90);
    private static final Color COR_CINZA_MEDIO = new Color(180, 180, 180);
    private static final Color COR_BRANCO = Color.WHITE;
    private static final Color COR_TEXTO = new Color(50, 50, 50);

    public JanelaRelatorios() {
        setTitle("Relatórios de Serviços com Período");
        setSize(1400, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        try {
            servicoCtrl = new ServicoController();
            clienteCtrl = new ClienteController();
            pacienteCtrl = new PacienteController();
            configurarInterface();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao inicializar: " + e.getMessage());
        }
        
        setVisible(true);
    }

    private void configurarInterface() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(COR_FUNDO_GERAL);

        JPanel painelOpcoes = criarPainelOpcoes();
        add(painelOpcoes, BorderLayout.NORTH);

        areaRelatorio = new JTextArea();
        areaRelatorio.setFont(new Font("Courier New", Font.PLAIN, 10));
        areaRelatorio.setEditable(false);
        areaRelatorio.setMargin(new Insets(10, 10, 10, 10));
        areaRelatorio.setBackground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(areaRelatorio);
        add(scrollPane, BorderLayout.CENTER);

        JPanel painelBotoes = criarPainelBotoes();
        add(painelBotoes, BorderLayout.SOUTH);
    }

    private JPanel criarPainelOpcoes() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Opções de Relatório"));
        painel.setBackground(Color.WHITE);
        painel.setPreferredSize(new Dimension(0, 220));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // LINHA 1 - Tipo de Relatório
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.12;
        JLabel lblTipo = new JLabel("Tipo:");
        lblTipo.setFont(new Font("Segoe UI", Font.BOLD, 10));
        painel.add(lblTipo, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.25;
        cmbTipoRelatorio = new JComboBox<>(new String[]{
            "Por Período",
            "Por Dentista + Período",
            "Por Laboratório + Período",
            "Por Paciente + Período",
            "Por Status + Período",
            "Por Dentista + Status + Período",
            "Por Laboratório + Status + Período",
            "Resumo Período"
        });
        cmbTipoRelatorio.addActionListener(e -> {
            atualizarCombosSecundarios();
        });
        painel.add(cmbTipoRelatorio, gbc);
        
        // Data Inicial
        gbc.gridx = 2;
        gbc.weightx = 0.12;
        JLabel lblDataInicio = new JLabel("Data Início:");
        lblDataInicio.setFont(new Font("Segoe UI", Font.BOLD, 10));
        painel.add(lblDataInicio, gbc);
        
        gbc.gridx = 3;
        gbc.weightx = 0.2;
        spinnerDataInicio = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editorInicio = new JSpinner.DateEditor(spinnerDataInicio, "dd/MM/yyyy");
        spinnerDataInicio.setEditor(editorInicio);
        spinnerDataInicio.setValue(java.sql.Date.valueOf(LocalDate.now().minusMonths(1)));
        painel.add(spinnerDataInicio, gbc);
        
        // Data Final
        gbc.gridx = 4;
        gbc.weightx = 0.12;
        JLabel lblDataFim = new JLabel("Data Fim:");
        lblDataFim.setFont(new Font("Segoe UI", Font.BOLD, 10));
        painel.add(lblDataFim, gbc);
        
        gbc.gridx = 5;
        gbc.weightx = 0.2;
        spinnerDataFim = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editorFim = new JSpinner.DateEditor(spinnerDataFim, "dd/MM/yyyy");
        spinnerDataFim.setEditor(editorFim);
        spinnerDataFim.setValue(java.sql.Date.valueOf(LocalDate.now()));
        painel.add(spinnerDataFim, gbc);
        
        // LINHA 2 - Filtros Secundários
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.12;
        lblDentista = new JLabel("Dentista:");
        lblDentista.setFont(new Font("Segoe UI", Font.BOLD, 10));
        painel.add(lblDentista, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.25;
        cmbDentista = new JComboBox<>();
        cmbDentista.setEnabled(false);
        carregarDentistas();
        painel.add(cmbDentista, gbc);
        
        gbc.gridx = 2;
        gbc.weightx = 0.12;
        lblLaboratorio = new JLabel("Laboratório:");
        lblLaboratorio.setFont(new Font("Segoe UI", Font.BOLD, 10));
        painel.add(lblLaboratorio, gbc);
        
        gbc.gridx = 3;
        gbc.weightx = 0.2;
        cmbLaboratorio = new JComboBox<>();
        cmbLaboratorio.setEnabled(false);
        carregarLaboratorios();
        painel.add(cmbLaboratorio, gbc);
        
        gbc.gridx = 4;
        gbc.weightx = 0.12;
        lblStatus = new JLabel("Status:");
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 10));
        painel.add(lblStatus, gbc);
        
        gbc.gridx = 5;
        gbc.weightx = 0.2;
        cmbStatus = new JComboBox<>(new String[]{
            "(Todos)",
            "Recebido",
            "Em producao",
            "Finalizado",
            "Entregue",
            "Cancelado",
            "Atrasado"
        });
        cmbStatus.setEnabled(false);
        painel.add(cmbStatus, gbc);
        
        // LINHA 3 - Paciente e Botão Gerar
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.12;
        lblPaciente = new JLabel("Paciente:");
        lblPaciente.setFont(new Font("Segoe UI", Font.BOLD, 10));
        painel.add(lblPaciente, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.25;
        cmbPaciente = new JComboBox<>();
        cmbPaciente.setEnabled(false);
        carregarPacientes();
        painel.add(cmbPaciente, gbc);
        
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.gridwidth = 4;
        gbc.weightx = 0.5;
        JButton btnGerar = criarBotao("Gerar Relatório");
        btnGerar.addActionListener(e -> gerarRelatorio());
        painel.add(btnGerar, gbc);
        
        return painel;
    }

    private void atualizarCombosSecundarios() {
        String tipo = cmbTipoRelatorio.getSelectedItem().toString();
        
        System.out.println("\n========== ATUALIZANDO COMBOS ==========");
        System.out.println("Tipo selecionado: " + tipo);
        
        cmbDentista.setEnabled(false);
        cmbLaboratorio.setEnabled(false);
        cmbPaciente.setEnabled(false);
        cmbStatus.setEnabled(false);
        
        if (tipo.equals("Por Dentista + Período")) {
            cmbDentista.setEnabled(true);
            System.out.println("✓ Habilitado: Dentista");
        } else if (tipo.equals("Por Laboratório + Período")) {
            cmbLaboratorio.setEnabled(true);
            System.out.println("✓ Habilitado: Laboratório");
        } else if (tipo.equals("Por Paciente + Período")) {
            cmbPaciente.setEnabled(true);
            System.out.println("✓ Habilitado: Paciente");
        } else if (tipo.equals("Por Status + Período")) {
            cmbStatus.setEnabled(true);
            System.out.println("✓ Habilitado: Status");
        } else if (tipo.equals("Por Dentista + Status + Período")) {
            cmbDentista.setEnabled(true);
            cmbStatus.setEnabled(true);
            System.out.println("✓ Habilitado: Dentista + Status");
        } else if (tipo.equals("Por Laboratório + Status + Período")) {
            cmbLaboratorio.setEnabled(true);
            cmbStatus.setEnabled(true);
            System.out.println("✓ Habilitado: Laboratório + Status");
        }
        
        System.out.println("Dentista.enabled: " + cmbDentista.isEnabled());
        System.out.println("Laboratório.enabled: " + cmbLaboratorio.isEnabled());
        System.out.println("Paciente.enabled: " + cmbPaciente.isEnabled());
        System.out.println("Status.enabled: " + cmbStatus.isEnabled());
        System.out.println("========================================\n");
    }

    private void carregarDentistas() {
        cmbDentista.removeAllItems();
        cmbDentista.addItem("(Todos)");
        List<Cliente> dentistas = clienteCtrl.listarDentistas();
        mapDentistas.clear();
        mapDentistas.put("(Todos)", -1);
        
        if (dentistas != null && !dentistas.isEmpty()) {
            for (Cliente c : dentistas) {
                if (c != null && c.getId() > 0) {
                    cmbDentista.addItem(c.getNome());
                    mapDentistas.put(c.getNome(), c.getId());
                }
            }
        }
    }

    private void carregarLaboratorios() {
        cmbLaboratorio.removeAllItems();
        cmbLaboratorio.addItem("(Todos)");
        List<Cliente> labs = clienteCtrl.listarLaboratorios();
        mapLaboratorios.clear();
        mapLaboratorios.put("(Todos)", -1);
        
        if (labs != null && !labs.isEmpty()) {
            for (Cliente c : labs) {
                if (c != null && c.getId() > 0) {
                    cmbLaboratorio.addItem(c.getNome());
                    mapLaboratorios.put(c.getNome(), c.getId());
                }
            }
        }
    }

    private void carregarPacientes() {
        cmbPaciente.removeAllItems();
        cmbPaciente.addItem("(Todos)");
        List<Paciente> pacientes = pacienteCtrl.listarTodos();
        mapPacientes.clear();
        mapPacientes.put("(Todos)", -1);
        
        if (pacientes != null && !pacientes.isEmpty()) {
            for (Paciente p : pacientes) {
                if (p != null && p.getId() > 0) {
                    cmbPaciente.addItem(p.getNome());
                    mapPacientes.put(p.getNome(), p.getId());
                }
            }
        }
    }

    private LocalDate obterDataSpinner(JSpinner spinner) {
        java.util.Date dataSpinner = (java.util.Date) spinner.getValue();
        return new java.sql.Date(dataSpinner.getTime()).toLocalDate();
    }

    private void gerarRelatorio() {
        try {
            LocalDate dataInicio = obterDataSpinner(spinnerDataInicio);
            LocalDate dataFim = obterDataSpinner(spinnerDataFim);
            
            if (dataInicio.isAfter(dataFim)) {
                JOptionPane.showMessageDialog(this, "Data inicial não pode ser após a data final!");
                return;
            }
            
            String tipo = cmbTipoRelatorio.getSelectedItem().toString();
            
            switch(tipo) {
                case "Por Período":
                    gerarRelatorioPorPeriodo(dataInicio, dataFim);
                    break;
                case "Por Dentista + Período":
                    gerarRelatorioPorDentistaPeriodo(dataInicio, dataFim);
                    break;
                case "Por Laboratório + Período":
                    gerarRelatorioPorLaboratorioPeriodo(dataInicio, dataFim);
                    break;
                case "Por Paciente + Período":
                    gerarRelatorioPorPacientePeriodo(dataInicio, dataFim);
                    break;
                case "Por Status + Período":
                    gerarRelatorioPorStatusPeriodo(dataInicio, dataFim);
                    break;
                case "Por Dentista + Status + Período":
                    gerarRelatorioPorDentistaStatusPeriodo(dataInicio, dataFim);
                    break;
                case "Por Laboratório + Status + Período":
                    gerarRelatorioPorLaboratorioStatusPeriodo(dataInicio, dataFim);
                    break;
                case "Resumo Período":
                    gerarResumoPeríodo(dataInicio, dataFim);
                    break;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao gerar relatório: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private List<Servico> filtrarServicoPorPeriodo(LocalDate inicio, LocalDate fim, String filtroStatus, Integer idDentista, Integer idLaboratorio, Integer idPaciente) {
        List<Servico> todos = servicoCtrl.listarTodos();
        List<Servico> filtrados = new ArrayList<>();
        
        for (Servico s : todos) {
            boolean emPeriodo = false;
            if (s.getDataEntrada() != null && !s.getDataEntrada().isBefore(inicio) && !s.getDataEntrada().isAfter(fim)) {
                emPeriodo = true;
            }
            if (s.getDataPrevistaSaida() != null && !s.getDataPrevistaSaida().isBefore(inicio) && !s.getDataPrevistaSaida().isAfter(fim)) {
                emPeriodo = true;
            }
            
            if (!emPeriodo) continue;
            
            if (!filtroStatus.equals("(Todos)")) {
                boolean matchStatus = false;
                
                if (filtroStatus.equals("Atrasado")) {
                    if (!s.getStatus().equals("Entregue") && s.getDataPrevistaSaida() != null && s.getDataPrevistaSaida().isBefore(LocalDate.now())) {
                        matchStatus = true;
                    }
                } else {
                    if (s.getStatus().equals(filtroStatus)) {
                        matchStatus = true;
                    }
                }
                
                if (!matchStatus) continue;
            }
            
            if (idDentista != null && idDentista > 0 && s.getIdDentista() != idDentista) continue;
            
            if (idLaboratorio != null && idLaboratorio > 0 && s.getIdLaboratorio() != idLaboratorio) continue;
            
            if (idPaciente != null && idPaciente > 0 && s.getIdPaciente() != idPaciente) continue;
            
            filtrados.add(s);
        }
        
        return filtrados;
    }

    private void gerarRelatorioPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════════════\n");
        sb.append("          RELATÓRIO DE SERVIÇOS - PERÍODO\n");
        sb.append(String.format("          De %s até %s\n", dataInicio, dataFim));
        sb.append("═══════════════════════════════════════════════════════════════════\n\n");
        
        List<Servico> servicos = filtrarServicoPorPeriodo(dataInicio, dataFim, "(Todos)", -1, -1, -1);
        
        if (servicos.isEmpty()) {
            sb.append("Nenhum serviço encontrado no período.\n");
        } else {
            BigDecimal valorTotal = BigDecimal.ZERO;
            BigDecimal valorPago = BigDecimal.ZERO;
            
            sb.append(String.format("%-20s | %-20s | %-12s | %-12s | %-12s | %s\n", 
                "Tipo", "Dentista", "Entrada", "Saída Prev", "Status", "Valor"));
            sb.append("─────────────────────────────────────────────────────────────────────────────\n");
            
            for (Servico s : servicos) {
                String dentista = "N/A";
                if (s.getIdDentista() > 0) {
                    Cliente c = clienteCtrl.pesquisarPorId(s.getIdDentista());
                    if (c != null) dentista = c.getNome();
                }
                
                if (s.getValorServico() != null) valorTotal = valorTotal.add(s.getValorServico());
                if (s.getValorPago() != null) valorPago = valorPago.add(s.getValorPago());
                
                String status = s.getStatus();
                if (!status.equals("Entregue") && s.getDataPrevistaSaida() != null && s.getDataPrevistaSaida().isBefore(LocalDate.now())) {
                    status = "ATRASADO";
                }
                
                sb.append(String.format("%-20s | %-20s | %-12s | %-12s | %-12s | R$ %.2f\n",
                    s.getTipoProtese() != null ? s.getTipoProtese() : "-",
                    dentista,
                    s.getDataEntrada(),
                    s.getDataPrevistaSaida(),
                    status,
                    s.getValorServico() != null ? s.getValorServico() : BigDecimal.ZERO));
            }
            
            sb.append("═════════════════════════════════════════════════════════════════════════════\n");
            sb.append(String.format("Total de Serviços: %d\n", servicos.size()));
            sb.append(String.format("Valor Total:       R$ %.2f\n", valorTotal));
            sb.append(String.format("Valor Pago:        R$ %.2f\n", valorPago));
            sb.append(String.format("Saldo:             R$ %.2f\n", valorTotal.subtract(valorPago)));
        }
        
        areaRelatorio.setText(sb.toString());
    }

    private void gerarRelatorioPorDentistaPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        String dentistaNome = cmbDentista.getSelectedItem().toString();
        Integer idDentista = mapDentistas.get(dentistaNome);
        if (idDentista == null) idDentista = -1;
        
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════════════\n");
        sb.append("     RELATÓRIO DE SERVIÇOS POR DENTISTA - PERÍODO\n");
        sb.append(String.format("     Dentista: %s\n", dentistaNome));
        sb.append(String.format("     De %s até %s\n", dataInicio, dataFim));
        sb.append("═══════════════════════════════════════════════════════════════════\n\n");
        
        List<Servico> servicos = filtrarServicoPorPeriodo(dataInicio, dataFim, "(Todos)", idDentista, -1, -1);
        
        if (servicos.isEmpty()) {
            sb.append("Nenhum serviço encontrado para este dentista no período.\n");
        } else {
            BigDecimal valorTotal = BigDecimal.ZERO;
            BigDecimal valorPago = BigDecimal.ZERO;
            
            sb.append(String.format("%-20s | %-20s | %-12s | %-12s | %-12s | %s\n", 
                "Tipo", "Paciente", "Entrada", "Saída Prev", "Status", "Valor"));
            sb.append("─────────────────────────────────────────────────────────────────────────────\n");
            
            for (Servico s : servicos) {
                String paciente = "N/A";
                if (s.getIdPaciente() > 0) {
                    Paciente p = pacienteCtrl.pesquisarPorId(s.getIdPaciente());
                    if (p != null) paciente = p.getNome();
                }
                
                if (s.getValorServico() != null) valorTotal = valorTotal.add(s.getValorServico());
                if (s.getValorPago() != null) valorPago = valorPago.add(s.getValorPago());
                
                String status = s.getStatus();
                if (!status.equals("Entregue") && s.getDataPrevistaSaida() != null && s.getDataPrevistaSaida().isBefore(LocalDate.now())) {
                    status = "ATRASADO";
                }
                
                sb.append(String.format("%-20s | %-20s | %-12s | %-12s | %-12s | R$ %.2f\n",
                    s.getTipoProtese() != null ? s.getTipoProtese() : "-",
                    paciente,
                    s.getDataEntrada(),
                    s.getDataPrevistaSaida(),
                    status,
                    s.getValorServico() != null ? s.getValorServico() : BigDecimal.ZERO));
            }
            
            sb.append("═════════════════════════════════════════════════════════════════════════════\n");
            sb.append(String.format("Total de Serviços: %d\n", servicos.size()));
            sb.append(String.format("Valor Total:       R$ %.2f\n", valorTotal));
            sb.append(String.format("Valor Pago:        R$ %.2f\n", valorPago));
            sb.append(String.format("Saldo:             R$ %.2f\n", valorTotal.subtract(valorPago)));
        }
        
        areaRelatorio.setText(sb.toString());
    }

    private void gerarRelatorioPorLaboratorioPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        String laboratorioNome = cmbLaboratorio.getSelectedItem().toString();
        Integer idLaboratorio = mapLaboratorios.get(laboratorioNome);
        if (idLaboratorio == null) idLaboratorio = -1;
        
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════════════\n");
        sb.append("    RELATÓRIO DE SERVIÇOS POR LABORATÓRIO - PERÍODO\n");
        sb.append(String.format("    Laboratório: %s\n", laboratorioNome));
        sb.append(String.format("    De %s até %s\n", dataInicio, dataFim));
        sb.append("═══════════════════════════════════════════════════════════════════\n\n");
        
        List<Servico> servicos = filtrarServicoPorPeriodo(dataInicio, dataFim, "(Todos)", -1, idLaboratorio, -1);
        
        if (servicos.isEmpty()) {
            sb.append("Nenhum serviço encontrado para este laboratório no período.\n");
        } else {
            BigDecimal valorTotal = BigDecimal.ZERO;
            BigDecimal valorPago = BigDecimal.ZERO;
            
            sb.append(String.format("%-20s | %-20s | %-12s | %-12s | %-12s | %s\n", 
                "Tipo", "Dentista", "Entrada", "Saída Prev", "Status", "Valor"));
            sb.append("─────────────────────────────────────────────────────────────────────────────\n");
            
            for (Servico s : servicos) {
                String dentista = "N/A";
                if (s.getIdDentista() > 0) {
                    Cliente c = clienteCtrl.pesquisarPorId(s.getIdDentista());
                    if (c != null) dentista = c.getNome();
                }
                
                if (s.getValorServico() != null) valorTotal = valorTotal.add(s.getValorServico());
                if (s.getValorPago() != null) valorPago = valorPago.add(s.getValorPago());
                
                String status = s.getStatus();
                if (!status.equals("Entregue") && s.getDataPrevistaSaida() != null && s.getDataPrevistaSaida().isBefore(LocalDate.now())) {
                    status = "ATRASADO";
                }
                
                sb.append(String.format("%-20s | %-20s | %-12s | %-12s | %-12s | R$ %.2f\n",
                    s.getTipoProtese() != null ? s.getTipoProtese() : "-",
                    dentista,
                    s.getDataEntrada(),
                    s.getDataPrevistaSaida(),
                    status,
                    s.getValorServico() != null ? s.getValorServico() : BigDecimal.ZERO));
            }
            
            sb.append("═════════════════════════════════════════════════════════════════════════════\n");
            sb.append(String.format("Total de Serviços: %d\n", servicos.size()));
            sb.append(String.format("Valor Total:       R$ %.2f\n", valorTotal));
            sb.append(String.format("Valor Pago:        R$ %.2f\n", valorPago));
            sb.append(String.format("Saldo:             R$ %.2f\n", valorTotal.subtract(valorPago)));
        }
        
        areaRelatorio.setText(sb.toString());
    }

    private void gerarRelatorioPorPacientePeriodo(LocalDate dataInicio, LocalDate dataFim) {
        String pacienteNome = cmbPaciente.getSelectedItem().toString();
        Integer idPaciente = mapPacientes.get(pacienteNome);
        if (idPaciente == null) idPaciente = -1;
        
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════════════\n");
        sb.append("     RELATÓRIO DE SERVIÇOS POR PACIENTE - PERÍODO\n");
        sb.append(String.format("     Paciente: %s\n", pacienteNome));
        sb.append(String.format("     De %s até %s\n", dataInicio, dataFim));
        sb.append("═══════════════════════════════════════════════════════════════════\n\n");
        
        List<Servico> servicos = filtrarServicoPorPeriodo(dataInicio, dataFim, "(Todos)", -1, -1, idPaciente);
        
        if (servicos.isEmpty()) {
            sb.append("Nenhum serviço encontrado para este paciente no período.\n");
        } else {
            BigDecimal valorTotal = BigDecimal.ZERO;
            BigDecimal valorPago = BigDecimal.ZERO;
            
            sb.append(String.format("%-20s | %-20s | %-12s | %-12s | %-12s | %s\n", 
                "Tipo", "Dentista", "Entrada", "Saída Prev", "Status", "Valor"));
            sb.append("─────────────────────────────────────────────────────────────────────────────\n");
            
            for (Servico s : servicos) {
                String dentista = "N/A";
                if (s.getIdDentista() > 0) {
                    Cliente c = clienteCtrl.pesquisarPorId(s.getIdDentista());
                    if (c != null) dentista = c.getNome();
                }
                
                if (s.getValorServico() != null) valorTotal = valorTotal.add(s.getValorServico());
                if (s.getValorPago() != null) valorPago = valorPago.add(s.getValorPago());
                
                String status = s.getStatus();
                if (!status.equals("Entregue") && s.getDataPrevistaSaida() != null && s.getDataPrevistaSaida().isBefore(LocalDate.now())) {
                    status = "ATRASADO";
                }
                
                sb.append(String.format("%-20s | %-20s | %-12s | %-12s | %-12s | R$ %.2f\n",
                    s.getTipoProtese() != null ? s.getTipoProtese() : "-",
                    dentista,
                    s.getDataEntrada(),
                    s.getDataPrevistaSaida(),
                    status,
                    s.getValorServico() != null ? s.getValorServico() : BigDecimal.ZERO));
            }
            
            sb.append("═════════════════════════════════════════════════════════════════════════════\n");
            sb.append(String.format("Total de Serviços: %d\n", servicos.size()));
            sb.append(String.format("Valor Total:       R$ %.2f\n", valorTotal));
            sb.append(String.format("Valor Pago:        R$ %.2f\n", valorPago));
            sb.append(String.format("Saldo:             R$ %.2f\n", valorTotal.subtract(valorPago)));
        }
        
        areaRelatorio.setText(sb.toString());
    }

    private void gerarRelatorioPorStatusPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        String filtroStatus = cmbStatus.getSelectedItem().toString();
        
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════════════\n");
        sb.append("     RELATÓRIO DE SERVIÇOS POR STATUS - PERÍODO\n");
        sb.append(String.format("     Status: %s\n", filtroStatus));
        sb.append(String.format("     De %s até %s\n", dataInicio, dataFim));
        sb.append("═══════════════════════════════════════════════════════════════════\n\n");
        
        List<Servico> servicos = filtrarServicoPorPeriodo(dataInicio, dataFim, filtroStatus, -1, -1, -1);
        
        if (servicos.isEmpty()) {
            sb.append(String.format("Nenhum serviço com status '%s' encontrado no período.\n", filtroStatus));
        } else {
            BigDecimal valorTotal = BigDecimal.ZERO;
            BigDecimal valorPago = BigDecimal.ZERO;
            
            sb.append(String.format("%-20s | %-20s | %-12s | %-12s | %-12s | %s\n", 
                "Tipo", "Dentista", "Entrada", "Saída Prev", "Status", "Valor"));
            sb.append("─────────────────────────────────────────────────────────────────────────────\n");
            
            for (Servico s : servicos) {
                String dentista = "N/A";
                if (s.getIdDentista() > 0) {
                    Cliente c = clienteCtrl.pesquisarPorId(s.getIdDentista());
                    if (c != null) dentista = c.getNome();
                }
                
                if (s.getValorServico() != null) valorTotal = valorTotal.add(s.getValorServico());
                if (s.getValorPago() != null) valorPago = valorPago.add(s.getValorPago());
                
                String status = s.getStatus();
                if (filtroStatus.equals("Atrasado")) {
                    status = "ATRASADO";
                } else if (!status.equals("Entregue") && s.getDataPrevistaSaida() != null && s.getDataPrevistaSaida().isBefore(LocalDate.now())) {
                    status = "ATRASADO";
                }
                
                sb.append(String.format("%-20s | %-20s | %-12s | %-12s | %-12s | R$ %.2f\n",
                    s.getTipoProtese() != null ? s.getTipoProtese() : "-",
                    dentista,
                    s.getDataEntrada(),
                    s.getDataPrevistaSaida(),
                    status,
                    s.getValorServico() != null ? s.getValorServico() : BigDecimal.ZERO));
            }
            
            sb.append("═════════════════════════════════════════════════════════════════════════════\n");
            sb.append(String.format("Total de Serviços: %d\n", servicos.size()));
            sb.append(String.format("Valor Total:       R$ %.2f\n", valorTotal));
            sb.append(String.format("Valor Pago:        R$ %.2f\n", valorPago));
            sb.append(String.format("Saldo:             R$ %.2f\n", valorTotal.subtract(valorPago)));
        }
        
        areaRelatorio.setText(sb.toString());
    }

    private void gerarRelatorioPorDentistaStatusPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        String dentistaNome = cmbDentista.getSelectedItem().toString();
        String filtroStatus = cmbStatus.getSelectedItem().toString();
        Integer idDentista = mapDentistas.get(dentistaNome);
        if (idDentista == null) idDentista = -1;
        
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════════════\n");
        sb.append("   RELATÓRIO - DENTISTA + STATUS - PERÍODO\n");
        sb.append(String.format("   Dentista: %s | Status: %s\n", dentistaNome, filtroStatus));
        sb.append(String.format("   De %s até %s\n", dataInicio, dataFim));
        sb.append("═══════════════════════════════════════════════════════════════════\n\n");
        
        List<Servico> servicos = filtrarServicoPorPeriodo(dataInicio, dataFim, filtroStatus, idDentista, -1, -1);
        
        if (servicos.isEmpty()) {
            sb.append("Nenhum serviço encontrado com esses critérios.\n");
        } else {
            BigDecimal valorTotal = BigDecimal.ZERO;
            BigDecimal valorPago = BigDecimal.ZERO;
            
            sb.append(String.format("%-20s | %-20s | %-12s | %-12s | %-12s | %s\n", 
                "Tipo", "Paciente", "Entrada", "Saída Prev", "Status", "Valor"));
            sb.append("─────────────────────────────────────────────────────────────────────────────\n");
            
            for (Servico s : servicos) {
                String paciente = "N/A";
                if (s.getIdPaciente() > 0) {
                    Paciente p = pacienteCtrl.pesquisarPorId(s.getIdPaciente());
                    if (p != null) paciente = p.getNome();
                }
                
                if (s.getValorServico() != null) valorTotal = valorTotal.add(s.getValorServico());
                if (s.getValorPago() != null) valorPago = valorPago.add(s.getValorPago());
                
                String status = s.getStatus();
                if (filtroStatus.equals("Atrasado")) {
                    status = "ATRASADO";
                } else if (!status.equals("Entregue") && s.getDataPrevistaSaida() != null && s.getDataPrevistaSaida().isBefore(LocalDate.now())) {
                    status = "ATRASADO";
                }
                
                sb.append(String.format("%-20s | %-20s | %-12s | %-12s | %-12s | R$ %.2f\n",
                    s.getTipoProtese() != null ? s.getTipoProtese() : "-",
                    paciente,
                    s.getDataEntrada(),
                    s.getDataPrevistaSaida(),
                    status,
                    s.getValorServico() != null ? s.getValorServico() : BigDecimal.ZERO));
            }
            
            sb.append("═════════════════════════════════════════════════════════════════════════════\n");
            sb.append(String.format("Total de Serviços: %d\n", servicos.size()));
            sb.append(String.format("Valor Total:       R$ %.2f\n", valorTotal));
            sb.append(String.format("Valor Pago:        R$ %.2f\n", valorPago));
            sb.append(String.format("Saldo:             R$ %.2f\n", valorTotal.subtract(valorPago)));
        }
        
        areaRelatorio.setText(sb.toString());
    }

    private void gerarRelatorioPorLaboratorioStatusPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        String laboratorioNome = cmbLaboratorio.getSelectedItem().toString();
        String filtroStatus = cmbStatus.getSelectedItem().toString();
        Integer idLaboratorio = mapLaboratorios.get(laboratorioNome);
        if (idLaboratorio == null) idLaboratorio = -1;
        
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════════════\n");
        sb.append("  RELATÓRIO - LABORATÓRIO + STATUS - PERÍODO\n");
        sb.append(String.format("  Laboratório: %s | Status: %s\n", laboratorioNome, filtroStatus));
        sb.append(String.format("  De %s até %s\n", dataInicio, dataFim));
        sb.append("═══════════════════════════════════════════════════════════════════\n\n");
        
        List<Servico> servicos = filtrarServicoPorPeriodo(dataInicio, dataFim, filtroStatus, -1, idLaboratorio, -1);
        
        if (servicos.isEmpty()) {
            sb.append("Nenhum serviço encontrado com esses critérios.\n");
        } else {
            BigDecimal valorTotal = BigDecimal.ZERO;
            BigDecimal valorPago = BigDecimal.ZERO;
            
            sb.append(String.format("%-20s | %-20s | %-12s | %-12s | %-12s | %s\n", 
                "Tipo", "Dentista", "Entrada", "Saída Prev", "Status", "Valor"));
            sb.append("─────────────────────────────────────────────────────────────────────────────\n");
            
            for (Servico s : servicos) {
                String dentista = "N/A";
                if (s.getIdDentista() > 0) {
                    Cliente c = clienteCtrl.pesquisarPorId(s.getIdDentista());
                    if (c != null) dentista = c.getNome();
                }
                
                if (s.getValorServico() != null) valorTotal = valorTotal.add(s.getValorServico());
                if (s.getValorPago() != null) valorPago = valorPago.add(s.getValorPago());
                
                String status = s.getStatus();
                if (filtroStatus.equals("Atrasado")) {
                    status = "ATRASADO";
                } else if (!status.equals("Entregue") && s.getDataPrevistaSaida() != null && s.getDataPrevistaSaida().isBefore(LocalDate.now())) {
                    status = "ATRASADO";
                }
                
                sb.append(String.format("%-20s | %-20s | %-12s | %-12s | %-12s | R$ %.2f\n",
                    s.getTipoProtese() != null ? s.getTipoProtese() : "-",
                    dentista,
                    s.getDataEntrada(),
                    s.getDataPrevistaSaida(),
                    status,
                    s.getValorServico() != null ? s.getValorServico() : BigDecimal.ZERO));
            }
            
            sb.append("═════════════════════════════════════════════════════════════════════════════\n");
            sb.append(String.format("Total de Serviços: %d\n", servicos.size()));
            sb.append(String.format("Valor Total:       R$ %.2f\n", valorTotal));
            sb.append(String.format("Valor Pago:        R$ %.2f\n", valorPago));
            sb.append(String.format("Saldo:             R$ %.2f\n", valorTotal.subtract(valorPago)));
        }
        
        areaRelatorio.setText(sb.toString());
    }

    private void gerarResumoPeríodo(LocalDate dataInicio, LocalDate dataFim) {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════════════\n");
        sb.append("              RESUMO EXECUTIVO - PERÍODO\n");
        sb.append(String.format("              De %s até %s\n", dataInicio, dataFim));
        sb.append("═══════════════════════════════════════════════════════════════════\n\n");
        
        List<Servico> todos = filtrarServicoPorPeriodo(dataInicio, dataFim, "(Todos)", -1, -1, -1);
        List<Servico> recebidos = filtrarServicoPorPeriodo(dataInicio, dataFim, "Recebido", -1, -1, -1);
        List<Servico> emProducao = filtrarServicoPorPeriodo(dataInicio, dataFim, "Em producao", -1, -1, -1);
        List<Servico> finalizados = filtrarServicoPorPeriodo(dataInicio, dataFim, "Finalizado", -1, -1, -1);
        List<Servico> entregues = filtrarServicoPorPeriodo(dataInicio, dataFim, "Entregue", -1, -1, -1);
        List<Servico> atrasados = filtrarServicoPorPeriodo(dataInicio, dataFim, "Atrasado", -1, -1, -1);
        
        BigDecimal valorTotal = BigDecimal.ZERO;
        BigDecimal valorPago = BigDecimal.ZERO;
        
        for (Servico s : todos) {
            if (s.getValorServico() != null) valorTotal = valorTotal.add(s.getValorServico());
            if (s.getValorPago() != null) valorPago = valorPago.add(s.getValorPago());
        }
        
        sb.append("ESTATÍSTICAS GERAIS:\n");
        sb.append("─────────────────────────────────────────────────────────────\n");
        sb.append(String.format("Total de Serviços:      %d\n", todos.size()));
        sb.append(String.format("  • Recebidos:          %d\n", recebidos.size()));
        sb.append(String.format("  • Em Produção:        %d\n", emProducao.size()));
        sb.append(String.format("  • Finalizados:        %d\n", finalizados.size()));
        sb.append(String.format("  • Entregues:          %d\n", entregues.size()));
        sb.append(String.format("  • Atrasados:          %d\n\n", atrasados.size()));
        
        double percentualEntrega = todos.size() > 0 ? (entregues.size() * 100.0) / todos.size() : 0;
        
        sb.append(String.format("Valor Total:            R$ %.2f\n", valorTotal));
        sb.append(String.format("Valor Pago:             R$ %.2f\n", valorPago));
        sb.append(String.format("Saldo a Receber:        R$ %.2f\n", valorTotal.subtract(valorPago)));
        sb.append(String.format("Taxa de Entrega:        %.1f%%\n\n", percentualEntrega));
        
        sb.append("ANÁLISE POR DENTISTA:\n");
        sb.append("─────────────────────────────────────────────────────────────\n");
        List<Cliente> dentistas = clienteCtrl.listarDentistas();
        if (dentistas != null && !dentistas.isEmpty()) {
            for (Cliente dentista : dentistas) {
                if (dentista != null && dentista.getId() > 0) {
                    List<Servico> servDentista = filtrarServicoPorPeriodo(dataInicio, dataFim, "(Todos)", dentista.getId(), -1, -1);
                    if (!servDentista.isEmpty()) {
                        BigDecimal recDentista = BigDecimal.ZERO;
                        for (Servico s : servDentista) {
                            if (s.getValorServico() != null) recDentista = recDentista.add(s.getValorServico());
                        }
                        sb.append(String.format("  %-25s: %d serviços | R$ %.2f\n", dentista.getNome(), servDentista.size(), recDentista));
                    }
                }
            }
        }
        
        areaRelatorio.setText(sb.toString());
    }

    private JPanel criarPainelBotoes() {
        JPanel painel = new JPanel();
        painel.setBackground(COR_BRANCO);
        painel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COR_CINZA_MEDIO));
        painel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 12));

        JButton btnExportar = criarBotao("Exportar TXT");
        btnExportar.addActionListener(e -> exportarRelatorioTXT());
        painel.add(btnExportar);

        JButton btnLimpar = criarBotao("Limpar");
        btnLimpar.addActionListener(e -> areaRelatorio.setText(""));
        painel.add(btnLimpar);

        JButton btnFechar = criarBotao("Fechar");
        btnFechar.addActionListener(e -> dispose());
        painel.add(btnFechar);

        return painel;
    }

    private void exportarRelatorioTXT() {
        if (areaRelatorio.getText() == null || areaRelatorio.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Gere um relatório primeiro!");
            return;
        }
        
        try {
            String nomeArquivo = "relatorio_" + LocalDate.now() + ".txt";
            FileWriter writer = new FileWriter(nomeArquivo);
            writer.write(areaRelatorio.getText());
            writer.close();
            
            JOptionPane.showMessageDialog(this, "✓ Relatório exportado com sucesso!\nArquivo: " + nomeArquivo);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erro ao exportar: " + e.getMessage());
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
}