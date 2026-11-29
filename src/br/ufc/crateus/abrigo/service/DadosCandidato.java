package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.model.adocao.TipoMoradia;
import br.ufc.crateus.abrigo.model.animal.Especie;
import br.ufc.crateus.abrigo.model.animal.Porte;


public class DadosCandidato {

    private String nome;
    private String email;
    private String telefone;
    private String cidade;
    private TipoMoradia tipoMoradia;
    private boolean possuiOutrosAnimais;
    private boolean temCriancas;
    private boolean experiencia;
    private boolean aceitaAnimalEmTratamento;
    private Especie especiePreferida;
    private Porte portePreferido;

    public String getNome() {
        return nome;
    }

    public DadosCandidato setNome(String nome) {
        this.nome = nome;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public DadosCandidato setEmail(String email) {
        this.email = email;
        return this;
    }

    public String getTelefone() {
        return telefone;
    }

    public DadosCandidato setTelefone(String telefone) {
        this.telefone = telefone;
        return this;
    }

    public String getCidade() {
        return cidade;
    }

    public DadosCandidato setCidade(String cidade) {
        this.cidade = cidade;
        return this;
    }

    public TipoMoradia getTipoMoradia() {
        return tipoMoradia;
    }

    public DadosCandidato setTipoMoradia(TipoMoradia tipoMoradia) {
        this.tipoMoradia = tipoMoradia;
        return this;
    }

    public boolean isPossuiOutrosAnimais() {
        return possuiOutrosAnimais;
    }

    public DadosCandidato setPossuiOutrosAnimais(boolean possuiOutrosAnimais) {
        this.possuiOutrosAnimais = possuiOutrosAnimais;
        return this;
    }

    public boolean isTemCriancas() {
        return temCriancas;
    }

    public DadosCandidato setTemCriancas(boolean temCriancas) {
        this.temCriancas = temCriancas;
        return this;
    }

    public boolean isExperiencia() {
        return experiencia;
    }

    public DadosCandidato setExperiencia(boolean experiencia) {
        this.experiencia = experiencia;
        return this;
    }

    public boolean isAceitaAnimalEmTratamento() {
        return aceitaAnimalEmTratamento;
    }

    public DadosCandidato setAceitaAnimalEmTratamento(boolean aceitaAnimalEmTratamento) {
        this.aceitaAnimalEmTratamento = aceitaAnimalEmTratamento;
        return this;
    }

    public Especie getEspeciePreferida() {
        return especiePreferida;
    }

    public DadosCandidato setEspeciePreferida(Especie especiePreferida) {
        this.especiePreferida = especiePreferida;
        return this;
    }

    public Porte getPortePreferido() {
        return portePreferido;
    }

    public DadosCandidato setPortePreferido(Porte portePreferido) {
        this.portePreferido = portePreferido;
        return this;
    }
}
