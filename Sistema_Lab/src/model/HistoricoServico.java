package model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Classe que representa o histórico de alterações de um serviço
 * @author Laboratório de Próteses
 */
public class HistoricoServico implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private int idServico;
    private LocalDateTime dataAlteracao;
    private String campoAlterado;
    private String valorAnterior;
    private String valorNovo;
    private String tipoAlteracao; // STATUS, TECNICO, PRAZO, OBSERVACAO
    private String observacoes;

    // Construtores
    public HistoricoServico() {
    }

    public HistoricoServico(int idServico, String campoAlterado, String valorAnterior, String valorNovo, String tipoAlteracao) {
        this.idServico = idServico;
        this.dataAlteracao = LocalDateTime.now();
        this.campoAlterado = campoAlterado;
        this.valorAnterior = valorAnterior;
        this.valorNovo = valorNovo;
        this.tipoAlteracao = tipoAlteracao;
    }

    public HistoricoServico(int id, int idServico, LocalDateTime dataAlteracao, String campoAlterado, 
                           String valorAnterior, String valorNovo, String tipoAlteracao, String observacoes) {
        this.id = id;
        this.idServico = idServico;
        this.dataAlteracao = dataAlteracao;
        this.campoAlterado = campoAlterado;
        this.valorAnterior = valorAnterior;
        this.valorNovo = valorNovo;
        this.tipoAlteracao = tipoAlteracao;
        this.observacoes = observacoes;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdServico() {
        return idServico;
    }

    public void setIdServico(int idServico) {
        this.idServico = idServico;
    }

    public LocalDateTime getDataAlteracao() {
        return dataAlteracao;
    }

    public void setDataAlteracao(LocalDateTime dataAlteracao) {
        this.dataAlteracao = dataAlteracao;
    }

    public String getCampoAlterado() {
        return campoAlterado;
    }

    public void setCampoAlterado(String campoAlterado) {
        this.campoAlterado = campoAlterado;
    }

    public String getValorAnterior() {
        return valorAnterior;
    }

    public void setValorAnterior(String valorAnterior) {
        this.valorAnterior = valorAnterior;
    }

    public String getValorNovo() {
        return valorNovo;
    }

    public void setValorNovo(String valorNovo) {
        this.valorNovo = valorNovo;
    }

    public String getTipoAlteracao() {
        return tipoAlteracao;
    }

    public void setTipoAlteracao(String tipoAlteracao) {
        this.tipoAlteracao = tipoAlteracao;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    @Override
    public String toString() {
        return "Alteração: " + campoAlterado + " (" + dataAlteracao + ")";
    }
}