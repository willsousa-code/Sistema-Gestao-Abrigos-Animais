package br.ufc.crateus.abrigo.model.adocao;

import br.ufc.crateus.abrigo.interfaces.Identificavel;
import br.ufc.crateus.abrigo.model.animal.Especie;
import br.ufc.crateus.abrigo.model.animal.Porte;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.util.GeradorId;

import java.time.LocalDate;
import java.util.Objects;


public class Candidato implements Identificavel {

    private final int id;
    private String nome;
    private String email;
    private String telefone;
    private String cidade;
    private TipoMoradia tipoMoradia;
    private boolean possuiOutrosAnimais;
    private boolean temCriancas;
    private boolean experienciaComAnimais;
    private boolean aceitaAnimalEmTratamento;
    /** Preferências opcionais: {@code null} significa "sem preferência". */
    private Especie especiePreferida;
    private Porte portePreferido;
    private Voluntario usuarioVinculado;
    private final LocalDate dataCadastro;

    public Candidato(String nome, String email, String telefone, String cidade, TipoMoradia tipoMoradia) {
        this.id = GeradorId.proximo(Candidato.class);
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.cidade = cidade;
        this.tipoMoradia = tipoMoradia;
        this.dataCadastro = LocalDate.now();
    }

    /** Define todas as preferências de uma vez. */
    public void definirPerfil(boolean possuiOutrosAnimais, boolean temCriancas, boolean experienciaComAnimais,
                              boolean aceitaAnimalEmTratamento, Especie especiePreferida, Porte portePreferido) {
        this.possuiOutrosAnimais = possuiOutrosAnimais;
        this.temCriancas = temCriancas;
        this.experienciaComAnimais = experienciaComAnimais;
        this.aceitaAnimalEmTratamento = aceitaAnimalEmTratamento;
        this.especiePreferida = especiePreferida;
        this.portePreferido = portePreferido;
    }

    public String getResumoPreferencias() {
        return String.format("%s | Espécie: %s | Porte: %s%s%s",
                tipoMoradia.getDescricao(),
                especiePreferida == null ? "qualquer" : especiePreferida.getDescricao(),
                portePreferido == null ? "qualquer" : portePreferido.getDescricao(),
                temCriancas ? " | tem crianças" : "",
                possuiOutrosAnimais ? " | tem outros animais" : "");
    }

    @Override
    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public TipoMoradia getTipoMoradia() {
        return tipoMoradia;
    }

    public void setTipoMoradia(TipoMoradia tipoMoradia) {
        this.tipoMoradia = tipoMoradia;
    }

    public boolean isPossuiOutrosAnimais() {
        return possuiOutrosAnimais;
    }

    public boolean isTemCriancas() {
        return temCriancas;
    }

    public boolean isExperienciaComAnimais() {
        return experienciaComAnimais;
    }

    public boolean isAceitaAnimalEmTratamento() {
        return aceitaAnimalEmTratamento;
    }

    public Especie getEspeciePreferida() {
        return especiePreferida;
    }

    public Porte getPortePreferido() {
        return portePreferido;
    }

    public Voluntario getUsuarioVinculado() {
        return usuarioVinculado;
    }

    public void setUsuarioVinculado(Voluntario usuarioVinculado) {
        this.usuarioVinculado = usuarioVinculado;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Candidato outro && outro.id == id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "#" + id + " " + nome;
    }
}
