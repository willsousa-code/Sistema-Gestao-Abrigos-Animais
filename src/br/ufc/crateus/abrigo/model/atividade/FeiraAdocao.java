package br.ufc.crateus.abrigo.model.atividade;

import java.time.LocalDateTime;

/** Feira para apresentar animais disponíveis ao público. */
public class FeiraAdocao extends Atividade {

    private int animaisPrevistos;

    public FeiraAdocao(String titulo, String descricao, LocalDateTime dataHora, String local,
                       int vagas, int animaisPrevistos) {
        super(titulo, descricao, dataHora, local, vagas);
        this.animaisPrevistos = animaisPrevistos;
    }

    @Override
    public TipoAtividade getTipo() {
        return TipoAtividade.FEIRA_ADOCAO;
    }

    @Override
    public String getDetalhesEspecificos() {
        return "Animais previstos na feira: " + animaisPrevistos;
    }

    public int getAnimaisPrevistos() {
        return animaisPrevistos;
    }

    public void setAnimaisPrevistos(int animaisPrevistos) {
        this.animaisPrevistos = animaisPrevistos;
    }
}
