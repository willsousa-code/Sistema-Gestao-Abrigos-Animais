package br.ufc.crateus.abrigo.model.animal;


public enum Temperamento {
    CALMO("Calmo"),
    BRINCALHAO("Brincalhão"),
    AGITADO("Agitado"),
    TIMIDO("Tímido");

    private final String descricao;

    Temperamento(String descricao) {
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
