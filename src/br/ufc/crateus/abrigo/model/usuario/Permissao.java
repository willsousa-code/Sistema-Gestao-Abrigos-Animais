package br.ufc.crateus.abrigo.model.usuario;

/**
 * Operações controladas pelo sistema de permissões.
 * Cada subclasse de {@link Usuario} define o seu próprio conjunto.
 */
public enum Permissao {
    VISUALIZAR_ANIMAIS("Visualizar animais"),
    SOLICITAR_ADOCAO("Solicitar adoção"),
    INSCREVER_ATIVIDADE("Inscrever-se em eventos e atividades"),

    ALTERAR_INFO_MEDICA("Alterar informações médicas"),
    CONSULTAR_HISTORICO_MEDICO("Consultar histórico médico"),
    EMITIR_RELATORIO_SAUDE("Emitir relatórios de saúde"),

    CADASTRAR_ANIMAL("Cadastrar animais"),
    EDITAR_ANIMAL("Editar animais"),
    REMOVER_ANIMAL("Remover animais"),
    GERENCIAR_USUARIOS("Gerenciar usuários"),
    GERENCIAR_CANDIDATOS("Gerenciar candidatos à adoção"),
    APROVAR_ADOCAO("Aprovar ou rejeitar adoções"),
    GERENCIAR_EVENTOS("Gerenciar eventos e atividades"),
    VER_RELATORIOS("Consultar relatórios"),
    VER_ESTATISTICAS("Visualizar estatísticas"),
    GERENCIAR_ABRIGO("Gerenciar informações do abrigo"),
    ENVIAR_AVISO("Enviar avisos gerais");

    private final String descricao;

    Permissao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
