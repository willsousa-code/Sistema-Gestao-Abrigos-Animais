package br.ufc.crateus.abrigo.model.animal;

import br.ufc.crateus.abrigo.exception.TratamentoCriticoException;
import br.ufc.crateus.abrigo.interfaces.Identificavel;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.util.Constantes;
import br.ufc.crateus.abrigo.util.GeradorId;

import java.time.LocalDate;
import java.util.Objects;

public class Animal implements Identificavel {

    private final int id;
    private String nome;
    private Especie especie;
    private String raca;
    private int idadeAnos;
    private Porte porte;
    private Temperamento temperamento;
    private String sexo;
    private boolean castrado;
    private LocalDate dataResgate;
    private String localResgate;
    private String observacoes;

    private EstadoSaude estadoSaude;
    private String descricaoSaude;
    private StatusAdocao statusAdocao;

    
    private Voluntario voluntarioResponsavel;

    public Animal(String nome, Especie especie, String raca, int idadeAnos, Porte porte,
                  EstadoSaude estadoSaude, String descricaoSaude, LocalDate dataResgate) {
        this.id = GeradorId.proximo(Animal.class);
        this.nome = nome;
        this.especie = especie;
        this.raca = raca;
        this.idadeAnos = idadeAnos;
        this.porte = porte;
        this.estadoSaude = estadoSaude;
        this.descricaoSaude = descricaoSaude;
        this.dataResgate = dataResgate;
        this.temperamento = Temperamento.CALMO;
        this.sexo = "Não informado";
      
        this.statusAdocao = estadoSaude == EstadoSaude.CRITICO ? StatusAdocao.INDISPONIVEL : StatusAdocao.DISPONIVEL;
    }

   
    public void alterarStatusAdocao(StatusAdocao novoStatus) throws TratamentoCriticoException {
        if (novoStatus.aceitaSolicitacao() && estadoSaude == EstadoSaude.CRITICO) {
            throw new TratamentoCriticoException(nome);
        }
        this.statusAdocao = novoStatus;
    }

    public boolean atualizarSaude(EstadoSaude novoEstado, String descricao) {
        this.estadoSaude = novoEstado;
        if (descricao != null && !descricao.isBlank()) {
            this.descricaoSaude = descricao;
        }
        if (novoEstado == EstadoSaude.CRITICO && statusAdocao.aceitaSolicitacao()) {
            this.statusAdocao = StatusAdocao.INDISPONIVEL;
            return true;
        }
        return false;
    }

    public boolean isDisponivelParaAdocao() {
        return statusAdocao.aceitaSolicitacao() && estadoSaude != EstadoSaude.CRITICO;
    }

    public boolean isIdoso() {
        return idadeAnos >= Constantes.IDADE_ANIMAL_IDOSO;
    }

    public String getIdadeFormatada() {
        if (idadeAnos == 0) {
            return "Filhote (< 1 ano)";
        }
        return idadeAnos + (idadeAnos == 1 ? " ano" : " anos");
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

    public Especie getEspecie() {
        return especie;
    }

    public void setEspecie(Especie especie) {
        this.especie = especie;
    }

    public String getRaca() {
        return raca;
    }

    public void setRaca(String raca) {
        this.raca = raca;
    }

    public int getIdadeAnos() {
        return idadeAnos;
    }

    public void setIdadeAnos(int idadeAnos) {
        this.idadeAnos = idadeAnos;
    }

    public Porte getPorte() {
        return porte;
    }

    public void setPorte(Porte porte) {
        this.porte = porte;
    }

    public Temperamento getTemperamento() {
        return temperamento;
    }

    public void setTemperamento(Temperamento temperamento) {
        this.temperamento = temperamento;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public boolean isCastrado() {
        return castrado;
    }

    public void setCastrado(boolean castrado) {
        this.castrado = castrado;
    }

    public LocalDate getDataResgate() {
        return dataResgate;
    }

    public void setDataResgate(LocalDate dataResgate) {
        this.dataResgate = dataResgate;
    }

    public String getLocalResgate() {
        return localResgate;
    }

    public void setLocalResgate(String localResgate) {
        this.localResgate = localResgate;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public EstadoSaude getEstadoSaude() {
        return estadoSaude;
    }

    public String getDescricaoSaude() {
        return descricaoSaude;
    }

    public StatusAdocao getStatusAdocao() {
        return statusAdocao;
    }

    public Voluntario getVoluntarioResponsavel() {
        return voluntarioResponsavel;
    }

    public void setVoluntarioResponsavel(Voluntario voluntarioResponsavel) {
        this.voluntarioResponsavel = voluntarioResponsavel;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Animal outro && outro.id == id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("#%02d %s (%s)", id, nome, especie.getDescricao());
    }
}
