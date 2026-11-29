package br.ufc.crateus.abrigo.model.notificacao;


public enum TipoNotificacao {
    NOVO_ANIMAL("Novo animal"),
    EVENTO("Evento"),
    VACINA("Vacina"),
    ADOCAO("Adoção"),
    CONSULTA("Consulta"),
    SAUDE("Saúde"),
    AVISO_GERAL("Aviso do abrigo");

    private final String descricao;

    TipoNotificacao(String descricao) {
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
