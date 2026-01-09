package model;

import java.time.LocalDateTime;

/**
 * Model Cliente - Representa Dentistas e Laboratorios
 * @author Laboratório de Próteses
 */
public class Cliente {
    private int id;
    private String nome;
    private String tipo; // 'dentista' ou 'laboratorio'
    private String cro; // CRO para dentista, CNPJ para laboratorio
    private String telefone;
    private String email;
    private String endereco;
    private String observacoes;
    private boolean ativo;
    private LocalDateTime dataCadastro;

    public Cliente() {
    }

    public Cliente(String nome, String tipo, String cro, String telefone, String email, String endereco) {
        this.nome = nome;
        this.tipo = tipo;
        this.cro = cro;
        this.telefone = telefone;
        this.email = email;
        this.endereco = endereco;
        this.ativo = true;
        this.dataCadastro = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getCro() { return cro; }
    public void setCro(String cro) { this.cro = cro; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDateTime dataCadastro) { this.dataCadastro = dataCadastro; }

    @Override
    public String toString() {
        return "Cliente{" + "id=" + id + ", nome='" + nome + '\'' + ", tipo='" + tipo + '\'' + '}';
    }
}