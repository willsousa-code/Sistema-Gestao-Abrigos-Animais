package br.ufc.crateus.abrigo.model.atividade;

/** Situação de um evento ou atividade. */
public enum StatusAtividade {
    ABERTA("Inscrições abertas"),
    ENCERRADA("Inscrições encerradas"),
    REALIZADA("Realizada"),
    CANCELADA("Cancelada");

    private final String descricao;

    StatusAtividade(String descricao) {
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
