package br.ufc.crateus.abrigo.model.atividade;


public enum StatusInscricao {
    CONFIRMADA("Confirmada"),
    CANCELADA("Cancelada"),
    PARTICIPOU("Participou"),
    FALTOU("Faltou");

    private final String descricao;

    StatusInscricao(String descricao) {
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
