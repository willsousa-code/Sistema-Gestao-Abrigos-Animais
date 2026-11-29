package br.ufc.crateus.abrigo.model.animal;

public enum Especie {
    CAO("Cão"),
    GATO("Gato"),
    OUTRO("Outros");

    private final String descricao;

    Especie(String descricao) {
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
