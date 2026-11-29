package br.ufc.crateus.abrigo.model.animal;


public enum EstadoSaude {
    SAUDAVEL("Saudável", false),
    EM_OBSERVACAO("Em observação", false),
    EM_TRATAMENTO("Em tratamento", true),
    CRITICO("Tratamento crítico", true);

    private final String descricao;
    private final boolean emTratamento;

    EstadoSaude(String descricao, boolean emTratamento) {
        this.descricao = descricao;
        this.emTratamento = emTratamento;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isEmTratamento() {
        return emTratamento;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
