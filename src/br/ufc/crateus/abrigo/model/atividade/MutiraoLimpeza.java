package br.ufc.crateus.abrigo.model.atividade;

import java.time.LocalDateTime;

/** Mutirão de limpeza das instalações do abrigo. */
public class MutiraoLimpeza extends Atividade {

    private String areas;
    private String materiaisNecessarios;

    public MutiraoLimpeza(String titulo, String descricao, LocalDateTime dataHora, String local,
                          int vagas, String areas, String materiaisNecessarios) {
        super(titulo, descricao, dataHora, local, vagas);
        this.areas = areas;
        this.materiaisNecessarios = materiaisNecessarios;
    }

    @Override
    public TipoAtividade getTipo() {
        return TipoAtividade.MUTIRAO_LIMPEZA;
    }

    @Override
    public String getDetalhesEspecificos() {
        return "Áreas: " + areas + " | Levar: " + materiaisNecessarios;
    }

    public String getAreas() {
        return areas;
    }

    public void setAreas(String areas) {
        this.areas = areas;
    }

    public String getMateriaisNecessarios() {
        return materiaisNecessarios;
    }

    public void setMateriaisNecessarios(String materiaisNecessarios) {
        this.materiaisNecessarios = materiaisNecessarios;
    }
}
