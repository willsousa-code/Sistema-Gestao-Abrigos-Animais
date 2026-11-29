package br.ufc.crateus.abrigo.model.adocao;


public enum TipoMoradia {
    APARTAMENTO("Apartamento"),
    CASA_SEM_QUINTAL("Casa sem quintal"),
    CASA_COM_QUINTAL("Casa com quintal"),
    SITIO_CHACARA("Sítio / chácara");

    private final String descricao;

    TipoMoradia(String descricao) {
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
