package br.com.robotica.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class EquipamentoRobotica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String categoria;

    @Column(nullable = false)
    private String codigoPatrimonio;

    @Column(nullable = false)
    private Integer quantidadeEstoque;

    @Column(nullable = false)
    private String tensaoOperacao;

    protected EquipamentoRobotica() {
    }

    public EquipamentoRobotica(String nome, String categoria, String codigoPatrimonio,
                               Integer quantidadeEstoque, String tensaoOperacao) {
        atualizarDados(nome, categoria, codigoPatrimonio, quantidadeEstoque, tensaoOperacao);
    }

    public void atualizarDados(String nome, String categoria, String codigoPatrimonio,
                               Integer quantidadeEstoque, String tensaoOperacao) {
        this.nome = nome;
        this.categoria = categoria;
        this.codigoPatrimonio = codigoPatrimonio;
        this.quantidadeEstoque = quantidadeEstoque;
        this.tensaoOperacao = tensaoOperacao;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getCodigoPatrimonio() {
        return codigoPatrimonio;
    }

    public Integer getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public String getTensaoOperacao() {
        return tensaoOperacao;
    }
}
