package br.ufc.crateus.abrigo.model.saude;

/** Situação de um tratamento. */
public enum StatusTratamento {
    EM_ANDAMENTO("Em andamento"),
    CONCLUIDO("Concluído"),
    SUSPENSO("Suspenso");

    private final String descricao;

    StatusTratamento(String descricao) {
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
