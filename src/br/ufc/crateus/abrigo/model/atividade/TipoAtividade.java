package br.ufc.crateus.abrigo.model.atividade;

/** Tipos de evento/atividade organizados pelo abrigo. */
public enum TipoAtividade {
    FEIRA_ADOCAO("Feira de Adoção"),
    CAMPANHA_VACINACAO("Campanha de Vacinação"),
    MUTIRAO_LIMPEZA("Mutirão de Limpeza"),
    EVENTO_BENEFICENTE("Evento Beneficente"),
    APOIO("Atividade de Apoio");

    private final String descricao;

    TipoAtividade(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
