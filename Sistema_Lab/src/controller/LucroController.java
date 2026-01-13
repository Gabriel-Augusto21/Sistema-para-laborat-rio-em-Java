package controller;

import dao.LucroDAO;
import dao.ServicoDAO;
import dao.ClienteDAO;
import model.Lucro;
import java.time.LocalDate;
import java.time.YearMonth;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LucroController {
    private LucroDAO lucroDAO;
    private ServicoDAO servicoDAO;
    private ClienteDAO clienteDAO;

    public LucroController() {
        try {
            this.lucroDAO = new LucroDAO();
            this.servicoDAO = new ServicoDAO();
            this.clienteDAO = new ClienteDAO();
        } catch (Exception e) {
            System.err.println("Erro ao inicializar DAOs: " + e.getMessage());
            this.lucroDAO = null;
        }
    }

    public int adicionarLucro(int idServico, int idCliente, BigDecimal valor, String tipoOrigem, String observacoes) {
        if (lucroDAO == null) {
            System.err.println("LucroDAO não inicializado");
            return -1;
        }
        
        if (idServico <= 0 || idCliente <= 0) {
            System.err.println("IDs de serviço e cliente são obrigatórios");
            return -1;
        }
        
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            System.err.println("Valor deve ser maior que zero");
            return -1;
        }

        try {
            Lucro lucro = new Lucro();
            lucro.setIdServico(idServico);
            lucro.setIdCliente(idCliente);
            lucro.setValor(valor);
            lucro.setTipoOrigem(tipoOrigem != null ? tipoOrigem.trim() : "Serviço");
            lucro.setDataLancamento(LocalDate.now());
            lucro.setMesReferencia(YearMonth.now().toString());
            lucro.setObservacoes(observacoes != null ? observacoes.trim() : null);

            int id = lucroDAO.criar(lucro);
            if (id > 0) {
                System.out.println("✓ Lucro adicionado com sucesso (ID: " + id + ")");
            }
            return id;
        } catch (Exception e) {
            System.err.println("Erro ao adicionar lucro: " + e.getMessage());
            return -1;
        }
    }

    public List<Lucro> pesquisarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (lucroDAO == null) {
            System.err.println("LucroDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (dataInicio == null || dataFim == null || dataInicio.isAfter(dataFim)) {
            System.err.println("Período inválido");
            return new ArrayList<>();
        }
        
        try {
            List<Lucro> lucros = lucroDAO.listarPorPeriodo(dataInicio, dataFim);
            if (lucros != null && !lucros.isEmpty()) {
                System.out.println("✓ " + lucros.size() + " registro(s) encontrado(s)");
            } else {
                System.out.println("Nenhum registro encontrado neste período");
            }
            return lucros != null ? lucros : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por período: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public BigDecimal pesquisarTotalPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        try {
            List<Lucro> lucros = pesquisarPorPeriodo(dataInicio, dataFim);
            BigDecimal total = BigDecimal.ZERO;
            for (Lucro lucro : lucros) {
                if (lucro != null && lucro.getValor() != null) {
                    total = total.add(lucro.getValor());
                }
            }
            System.out.println("✓ Total do período: R$ " + total);
            return total;
        } catch (Exception e) {
            System.err.println("Erro ao calcular total: " + e.getMessage());
            return BigDecimal.ZERO;
        }
    }

    public List<Lucro> pesquisarPorMes(String mes) {
        if (lucroDAO == null) {
            System.err.println("LucroDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (mes == null || mes.trim().isEmpty()) {
            System.err.println("Mês não pode ser vazio");
            return new ArrayList<>();
        }
        
        try {
            List<Lucro> lucros = lucroDAO.listarPorPeriodo(
                LocalDate.parse(mes + "-01"),
                LocalDate.parse(mes + "-31").withDayOfMonth(LocalDate.parse(mes + "-01").lengthOfMonth())
            );
            
            if (lucros != null && !lucros.isEmpty()) {
                System.out.println("✓ " + lucros.size() + " registro(s) encontrado(s)");
            } else {
                System.out.println("Nenhum registro encontrado neste mês");
            }
            return lucros != null ? lucros : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por mês: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Lucro> pesquisarPorCliente(int idCliente) {
        if (lucroDAO == null) {
            System.err.println("LucroDAO não inicializado");
            return new ArrayList<>();
        }
        
        if (idCliente <= 0) {
            System.err.println("ID do cliente inválido");
            return new ArrayList<>();
        }
        
        try {
            List<Lucro> todos = lucroDAO.listarPorPeriodo(LocalDate.now().minusYears(10), LocalDate.now().plusYears(1));
            List<Lucro> resultado = todos.stream()
                .filter(l -> l != null && l.getIdCliente() == idCliente)
                .collect(Collectors.toList());
            
            if (!resultado.isEmpty()) {
                System.out.println("✓ " + resultado.size() + " registro(s) encontrado(s)");
            } else {
                System.out.println("Nenhum registro encontrado para este cliente");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao pesquisar por cliente: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public BigDecimal pesquisarTotalCliente(int idCliente) {
        try {
            BigDecimal total = lucroDAO.obterLucroPorCliente(idCliente);
            System.out.println("✓ Total do cliente: R$ " + total);
            return total != null ? total : BigDecimal.ZERO;
        } catch (Exception e) {
            System.err.println("Erro ao calcular total: " + e.getMessage());
            return BigDecimal.ZERO;
        }
    }

    public BigDecimal pesquisarTotalMes(String mes) {
        try {
            BigDecimal total = lucroDAO.obterLucroPorMes(mes);
            System.out.println("✓ Total do mês " + mes + ": R$ " + total);
            return total != null ? total : BigDecimal.ZERO;
        } catch (Exception e) {
            System.err.println("Erro ao calcular total: " + e.getMessage());
            return BigDecimal.ZERO;
        }
    }

    public BigDecimal pesquisarTotalDia(LocalDate data) {
        try {
            BigDecimal total = lucroDAO.obterLucroPorDia(data);
            System.out.println("✓ Total do dia " + data + ": R$ " + total);
            return total != null ? total : BigDecimal.ZERO;
        } catch (Exception e) {
            System.err.println("Erro ao calcular total: " + e.getMessage());
            return BigDecimal.ZERO;
        }
    }

    public BigDecimal pesquisarTotal() {
        try {
            BigDecimal total = lucroDAO.obterLucroTotal();
            System.out.println("✓ Faturamento total: R$ " + total);
            return total != null ? total : BigDecimal.ZERO;
        } catch (Exception e) {
            System.err.println("Erro ao calcular total: " + e.getMessage());
            return BigDecimal.ZERO;
        }
    }

    public boolean editarLucro(int id, BigDecimal novoValor, String tipoOrigem, String observacoes) {
        if (lucroDAO == null) {
            System.err.println("LucroDAO não inicializado");
            return false;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return false;
        }

        try {
            List<Lucro> todos = pesquisarPorPeriodo(LocalDate.now().minusYears(10), LocalDate.now().plusYears(1));
            Lucro lucro = todos.stream()
                .filter(l -> l != null && l.getId() == id)
                .findFirst()
                .orElse(null);
            
            if (lucro == null) {
                System.err.println("Lucro não encontrado");
                return false;
            }

            if (novoValor != null && novoValor.compareTo(BigDecimal.ZERO) > 0) {
                lucro.setValor(novoValor);
            }
            if (tipoOrigem != null && !tipoOrigem.trim().isEmpty()) {
                lucro.setTipoOrigem(tipoOrigem.trim());
            }
            if (observacoes != null && !observacoes.trim().isEmpty()) {
                lucro.setObservacoes(observacoes.trim());
            }

            System.out.println("✓ Lucro editado (para persistir, implementar update no DAO)");
            return true;
        } catch (Exception e) {
            System.err.println("Erro ao editar lucro: " + e.getMessage());
            return false;
        }
    }

    public boolean apagarLucro(int id) {
        if (lucroDAO == null) {
            System.err.println("LucroDAO não inicializado");
            return false;
        }
        
        if (id <= 0) {
            System.err.println("ID inválido");
            return false;
        }

        try {
            boolean resultado = lucroDAO.deletar(id);
            if (resultado) {
                System.out.println("✓ Lucro apagado com sucesso");
            }
            return resultado;
        } catch (Exception e) {
            System.err.println("Erro ao apagar lucro: " + e.getMessage());
            return false;
        }
    }

    public int obterTotal() {
        try {
            List<Lucro> lucros = lucroDAO.listarPorPeriodo(LocalDate.now().minusYears(10), LocalDate.now().plusYears(1));
            return lucros != null ? lucros.size() : 0;
        } catch (Exception e) {
            System.err.println("Erro ao contar lucros: " + e.getMessage());
            return 0;
        }
    }

    public Map<String, Object> obterDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        
        try {
            dashboard.put("total_faturamento", pesquisarTotal());
            dashboard.put("faturamento_hoje", pesquisarTotalDia(LocalDate.now()));
            dashboard.put("faturamento_mes_atual", pesquisarTotalMes(YearMonth.now().toString()));
            
            int total = obterTotal();
            BigDecimal media = total > 0 ? pesquisarTotal().divide(BigDecimal.valueOf(total), 2, BigDecimal.ROUND_HALF_UP) : BigDecimal.ZERO;
            dashboard.put("ticket_medio", media);
            
            dashboard.put("total_registros", total);
        } catch (Exception e) {
            System.err.println("Erro ao gerar dashboard: " + e.getMessage());
        }
        
        return dashboard;
    }
}