package controller;

import dao.LucroDAO;
import dao.ServicoDAO;
import dao.ClienteDAO;
import model.Lucro;
import model.Servico;
import model.Cliente;
import java.time.LocalDate;
import java.time.YearMonth;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller para Lucros/Faturamento
 * @author Laboratório de Próteses
 */
public class LucroController {
    private LucroDAO lucroDAO;
    private ServicoDAO servicoDAO;
    private ClienteDAO clienteDAO;

    public LucroController() {
        this.lucroDAO = new LucroDAO();
        this.servicoDAO = new ServicoDAO();
        this.clienteDAO = new ClienteDAO();
    }

    public BigDecimal obterLucroTotal() {
        return lucroDAO.obterLucroTotal();
    }

    public BigDecimal obterLucroDiario(LocalDate data) {
        return lucroDAO.obterLucroPorDia(data);
    }

    public BigDecimal obterLucroMensal(String mes) {
        return lucroDAO.obterLucroPorMes(mes);
    }

    public BigDecimal obterLucroCliente(int idCliente) {
        return lucroDAO.obterLucroPorCliente(idCliente);
    }

    public BigDecimal obterLucroClienteMensal(int idCliente, String mes) {
        return lucroDAO.obterLucroPorClienteMes(idCliente, mes);
    }

    public Map<String, BigDecimal> obterLucrosPorMes(int ano) {
        Map<String, BigDecimal> lucrosPorMes = new HashMap<>();
        
        for (int mes = 1; mes <= 12; mes++) {
            String mesRef = String.format("%d-%02d", ano, mes);
            BigDecimal valor = lucroDAO.obterLucroPorMes(mesRef);
            lucrosPorMes.put(mesRef, valor);
        }
        
        return lucrosPorMes;
    }

    public Map<Integer, BigDecimal> obterLucrosPorCliente(String mes) {
        Map<Integer, BigDecimal> lucrosPorCliente = new HashMap<>();
        List<Cliente> clientes = clienteDAO.listarTodos();
        
        for (Cliente cliente : clientes) {
            BigDecimal valor = lucroDAO.obterLucroPorClienteMes(cliente.getId(), mes);
            if (valor.compareTo(BigDecimal.ZERO) > 0) {
                lucrosPorCliente.put(cliente.getId(), valor);
            }
        }
        
        return lucrosPorCliente;
    }

    public Map<LocalDate, BigDecimal> obterLucroDiariosPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        Map<LocalDate, BigDecimal> lucrosDiarios = new HashMap<>();
        
        List<Lucro> lucros = lucroDAO.listarPorPeriodo(dataInicio, dataFim);
        
        for (Lucro lucro : lucros) {
            LocalDate data = lucro.getDataLancamento();
            lucrosDiarios.put(
                data, 
                lucrosDiarios.getOrDefault(data, BigDecimal.ZERO).add(lucro.getValor())
            );
        }
        
        return lucrosDiarios;
    }

    public BigDecimal obterLucroMesAtual() {
        String mesAtual = YearMonth.now().toString();
        return obterLucroMensal(mesAtual);
    }

    public BigDecimal obterLucroHoje() {
        return obterLucroDiario(LocalDate.now());
    }
}