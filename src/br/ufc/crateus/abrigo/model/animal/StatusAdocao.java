package br.ufc.crateus.abrigo.model.animal;


public enum StatusAdocao {
    DISPONIVEL("Disponível", true),
    EM_PROCESSO("Em processo", true),
    ADOTADO("Adotado", false),
    INDISPONIVEL("Indisponível", false);

    private final String descricao;
    private final boolean aceitaSolicitacao;

    StatusAdocao(String descricao, boolean aceitaSolicitacao) {
        this.descricao = descricao;
        this.aceitaSolicitacao = aceitaSolicitacao;
    }

    public String getDescricao() {
        return descricao;
    }

    
    public boolean aceitaSolicitacao() {
        return aceitaSolicitacao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
