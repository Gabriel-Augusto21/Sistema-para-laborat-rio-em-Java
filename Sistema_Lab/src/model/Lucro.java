package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * Model Lucro - Faturamento e lucros
 * @author Laboratório de Próteses
 */
public class Lucro {
    private int id;
    private int idServico;
    private String tipoOrigem; // 'dentista' ou 'laboratorio'
    private int idCliente;
    private BigDecimal valor;
    private LocalDate dataLancamento;
    private String mesReferencia; // YYYY-MM
    private String observacoes;
    private LocalDateTime dataCriacao;

    public Lucro() {
    }

    public Lucro(int idServico, String tipoOrigem, int idCliente, BigDecimal valor, LocalDate dataLancamento) {
        this.idServico = idServico;
        this.tipoOrigem = tipoOrigem;
        this.idCliente = idCliente;
        this.valor = valor;
        this.dataLancamento = dataLancamento;
        this.dataCriacao = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdServico() { return idServico; }
    public void setIdServico(int idServico) { this.idServico = idServico; }

    public String getTipoOrigem() { return tipoOrigem; }
    public void setTipoOrigem(String tipoOrigem) { this.tipoOrigem = tipoOrigem; }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public LocalDate getDataLancamento() { return dataLancamento; }
    public void setDataLancamento(LocalDate dataLancamento) { this.dataLancamento = dataLancamento; }

    public String getMesReferencia() { return mesReferencia; }
    public void setMesReferencia(String mesReferencia) { this.mesReferencia = mesReferencia; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }

    @Override
    public String toString() {
        return "Lucro{" + "id=" + id + ", tipoOrigem='" + tipoOrigem + '\'' + ", valor=" + valor + '}';
    }
}