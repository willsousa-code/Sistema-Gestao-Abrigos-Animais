package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.model.animal.Especie;
import br.ufc.crateus.abrigo.model.animal.EstadoSaude;
import br.ufc.crateus.abrigo.model.animal.Porte;
import br.ufc.crateus.abrigo.model.animal.Temperamento;

import java.time.LocalDate;


public class DadosAnimal {

    private String nome;
    private Especie especie;
    private String raca;
    private String idade;
    private Porte porte;
    private EstadoSaude estadoSaude = EstadoSaude.SAUDAVEL;
    private String descricaoSaude;
    private LocalDate dataResgate;
    private Temperamento temperamento = Temperamento.CALMO;
    private String sexo;
    private boolean castrado;
    private String localResgate;
    private String observacoes;

    public String getNome() {
        return nome;
    }

    public DadosAnimal setNome(String nome) {
        this.nome = nome;
        return this;
    }

    public Especie getEspecie() {
        return especie;
    }

    public DadosAnimal setEspecie(Especie especie) {
        this.especie = especie;
        return this;
    }

    public String getRaca() {
        return raca;
    }

    public DadosAnimal setRaca(String raca) {
        this.raca = raca;
        return this;
    }

    public String getIdade() {
        return idade;
    }

    public DadosAnimal setIdade(String idade) {
        this.idade = idade;
        return this;
    }

    public Porte getPorte() {
        return porte;
    }

    public DadosAnimal setPorte(Porte porte) {
        this.porte = porte;
        return this;
    }

    public EstadoSaude getEstadoSaude() {
        return estadoSaude;
    }

    public DadosAnimal setEstadoSaude(EstadoSaude estadoSaude) {
        this.estadoSaude = estadoSaude;
        return this;
    }

    public String getDescricaoSaude() {
        return descricaoSaude;
    }

    public DadosAnimal setDescricaoSaude(String descricaoSaude) {
        this.descricaoSaude = descricaoSaude;
        return this;
    }

    public LocalDate getDataResgate() {
        return dataResgate;
    }

    public DadosAnimal setDataResgate(LocalDate dataResgate) {
        this.dataResgate = dataResgate;
        return this;
    }

    public Temperamento getTemperamento() {
        return temperamento;
    }

    public DadosAnimal setTemperamento(Temperamento temperamento) {
        this.temperamento = temperamento;
        return this;
    }

    public String getSexo() {
        return sexo;
    }

    public DadosAnimal setSexo(String sexo) {
        this.sexo = sexo;
        return this;
    }

    public boolean isCastrado() {
        return castrado;
    }

    public DadosAnimal setCastrado(boolean castrado) {
        this.castrado = castrado;
        return this;
    }

    public String getLocalResgate() {
        return localResgate;
    }

    public DadosAnimal setLocalResgate(String localResgate) {
        this.localResgate = localResgate;
        return this;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public DadosAnimal setObservacoes(String observacoes) {
        this.observacoes = observacoes;
        return this;
    }
}
