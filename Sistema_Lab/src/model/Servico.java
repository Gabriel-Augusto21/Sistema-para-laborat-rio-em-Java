package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * Model Servico - Entrada e Saida de proteses
 * @author Laboratório de Próteses
 */
public class Servico {
    private int id;
    private int idDentista;
    private int idLaboratorio;
    private int idPaciente;
    private String tipoProtese;
    private String material;
    private String descricao;
    private LocalDate dataEntrada;
    private LocalDate dataPrevistaSaida;
    private LocalDate dataSaida;
    private String status; // Recebido, Em producao, Finalizado, Entregue
    private BigDecimal valorServico;
    private BigDecimal valorPago;
    private String observacoesTecnicas;
    private LocalDateTime dataCriacao;

    public Servico() {
    }

    public Servico(int idDentista, int idLaboratorio, int idPaciente, String tipoProtese, 
                   LocalDate dataEntrada, LocalDate dataPrevistaSaida, BigDecimal valorServico) {
        this.idDentista = idDentista;
        this.idLaboratorio = idLaboratorio;
        this.idPaciente = idPaciente;
        this.tipoProtese = tipoProtese;
        this.dataEntrada = dataEntrada;
        this.dataPrevistaSaida = dataPrevistaSaida;
        this.valorServico = valorServico;
        this.status = "Recebido";
        this.valorPago = BigDecimal.ZERO;
        this.dataCriacao = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdDentista() { return idDentista; }
    public void setIdDentista(int idDentista) { this.idDentista = idDentista; }

    public int getIdLaboratorio() { return idLaboratorio; }
    public void setIdLaboratorio(int idLaboratorio) { this.idLaboratorio = idLaboratorio; }

    public int getIdPaciente() { return idPaciente; }
    public void setIdPaciente(int idPaciente) { this.idPaciente = idPaciente; }

    public String getTipoProtese() { return tipoProtese; }
    public void setTipoProtese(String tipoProtese) { this.tipoProtese = tipoProtese; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDate getDataEntrada() { return dataEntrada; }
    public void setDataEntrada(LocalDate dataEntrada) { this.dataEntrada = dataEntrada; }

    public LocalDate getDataPrevistaSaida() { return dataPrevistaSaida; }
    public void setDataPrevistaSaida(LocalDate dataPrevistaSaida) { this.dataPrevistaSaida = dataPrevistaSaida; }

    public LocalDate getDataSaida() { return dataSaida; }
    public void setDataSaida(LocalDate dataSaida) { this.dataSaida = dataSaida; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getValorServico() { return valorServico; }
    public void setValorServico(BigDecimal valorServico) { this.valorServico = valorServico; }

    public BigDecimal getValorPago() { return valorPago; }
    public void setValorPago(BigDecimal valorPago) { this.valorPago = valorPago; }

    public String getObservacoesTecnicas() { return observacoesTecnicas; }
    public void setObservacoesTecnicas(String observacoesTecnicas) { this.observacoesTecnicas = observacoesTecnicas; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }

    @Override
    public String toString() {
        return "Servico{" + "id=" + id + ", tipoProtese='" + tipoProtese + '\'' + ", status='" + status + '\'' + '}';
    }
}