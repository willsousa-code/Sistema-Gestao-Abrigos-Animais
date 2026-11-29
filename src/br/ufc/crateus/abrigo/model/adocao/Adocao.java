package br.ufc.crateus.abrigo.model.adocao;

import br.ufc.crateus.abrigo.interfaces.Identificavel;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.usuario.Administrador;
import br.ufc.crateus.abrigo.util.GeradorId;

import java.time.LocalDate;


public class Adocao implements Identificavel {

    private final int id;
    private final Animal animal;
    private final Candidato adotante;
    private final SolicitacaoAdocao solicitacao;
    private final Administrador aprovadoPor;
    private final LocalDate dataAdocao;

    private boolean devolvida;
    private LocalDate dataDevolucao;
    private String motivoDevolucao;

    public Adocao(SolicitacaoAdocao solicitacao, Administrador aprovadoPor, LocalDate dataAdocao) {
        this.id = GeradorId.proximo(Adocao.class);
        this.solicitacao = solicitacao;
        this.animal = solicitacao.getAnimal();
        this.adotante = solicitacao.getCandidato();
        this.aprovadoPor = aprovadoPor;
        this.dataAdocao = dataAdocao;
    }

    public void registrarDevolucao(String motivo, LocalDate data) {
        this.devolvida = true;
        this.motivoDevolucao = motivo;
        this.dataDevolucao = data;
    }

    @Override
    public int getId() {
        return id;
    }

    public Animal getAnimal() {
        return animal;
    }

    public Candidato getAdotante() {
        return adotante;
    }

    public SolicitacaoAdocao getSolicitacao() {
        return solicitacao;
    }

    public Administrador getAprovadoPor() {
        return aprovadoPor;
    }

    public LocalDate getDataAdocao() {
        return dataAdocao;
    }

    public boolean isDevolvida() {
        return devolvida;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public String getMotivoDevolucao() {
        return motivoDevolucao;
    }

    public String getSituacao() {
        return devolvida ? "Devolvido" : "Ativa";
    }
}
