package br.ufc.crateus.abrigo.model.atividade;

import java.time.LocalDateTime;

/** Campanha de vacinação aberta à comunidade. */
public class CampanhaVacinacao extends Atividade {

    private String vacinaOfertada;
    private int metaAnimais;

    public CampanhaVacinacao(String titulo, String descricao, LocalDateTime dataHora, String local,
                             int vagas, String vacinaOfertada, int metaAnimais) {
        super(titulo, descricao, dataHora, local, vagas);
        this.vacinaOfertada = vacinaOfertada;
        this.metaAnimais = metaAnimais;
    }

    @Override
    public TipoAtividade getTipo() {
        return TipoAtividade.CAMPANHA_VACINACAO;
    }

    @Override
    public String getDetalhesEspecificos() {
        return "Vacina: " + vacinaOfertada + " | Meta: " + metaAnimais + " animais vacinados";
    }

    public String getVacinaOfertada() {
        return vacinaOfertada;
    }

    public void setVacinaOfertada(String vacinaOfertada) {
        this.vacinaOfertada = vacinaOfertada;
    }

    public int getMetaAnimais() {
        return metaAnimais;
    }

    public void setMetaAnimais(int metaAnimais) {
        this.metaAnimais = metaAnimais;
    }
}
