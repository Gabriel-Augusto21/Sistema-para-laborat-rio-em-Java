package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Model Calendario - Agenda de entregas
 * @author Laboratório de Próteses
 */
public class Calendario {
    private int id;
    private int idServico;
    private LocalDate dataPrevista;
    private String status; // Agendado, Concluido, Cancelado
    private String notas;
    private LocalDateTime dataCriacao;

    public Calendario() {
    }

    public Calendario(int idServico, LocalDate dataPrevista) {
        this.idServico = idServico;
        this.dataPrevista = dataPrevista;
        this.status = "Agendado";
        this.dataCriacao = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdServico() { return idServico; }
    public void setIdServico(int idServico) { this.idServico = idServico; }

    public LocalDate getDataPrevista() { return dataPrevista; }
    public void setDataPrevista(LocalDate dataPrevista) { this.dataPrevista = dataPrevista; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }

    @Override
    public String toString() {
        return "Calendario{" + "id=" + id + ", idServico=" + idServico + ", dataPrevista=" + dataPrevista + '}';
    }
}