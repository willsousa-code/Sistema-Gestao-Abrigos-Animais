package br.ufc.crateus.abrigo.service;

public enum TipoRelatorio {
    ANIMAIS_RESGATADOS("Animais Resgatados"),
    ADOCOES_REALIZADAS("Adoções Realizadas"),
    ANIMAIS_EM_TRATAMENTO("Animais em Tratamento"),
    VOLUNTARIOS_ATIVOS("Voluntários Ativos"),
    EVENTOS_REALIZADOS("Eventos Realizados"),
    ESPECIES_RESGATADAS("Espécies Mais Resgatadas"),
    TAXA_ADOCAO_MENSAL("Taxa de Adoção Mensal");

    private final String descricao;

    TipoRelatorio(String descricao) {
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
