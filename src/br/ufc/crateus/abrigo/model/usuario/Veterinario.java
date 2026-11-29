package br.ufc.crateus.abrigo.model.usuario;

import java.util.EnumSet;
import java.util.Set;

/** Veterinário: único perfil que pode alterar informações médicas dos animais (regra 4). */
public class Veterinario extends Usuario {

    private static final Set<Permissao> PERMISSOES = EnumSet.of(
            Permissao.VISUALIZAR_ANIMAIS,
            Permissao.ALTERAR_INFO_MEDICA,
            Permissao.CONSULTAR_HISTORICO_MEDICO,
            Permissao.EMITIR_RELATORIO_SAUDE);

    private String crmv;
    private String especialidade;

    public Veterinario(String nome, String email, String senha, String telefone,
                       String crmv, String especialidade) {
        super(nome, email, senha, telefone);
        this.crmv = crmv;
        this.especialidade = especialidade;
    }

    @Override
    public TipoUsuario getTipo() {
        return TipoUsuario.VETERINARIO;
    }

    @Override
    protected Set<Permissao> definirPermissoes() {
        return PERMISSOES;
    }

    @Override
    public String getDetalhePerfil() {
        return (crmv.toUpperCase().startsWith("CRMV") ? crmv : "CRMV " + crmv) + (especialidade == null || especialidade.isBlank() ? "" : " - " + especialidade);
    }

    public String getCrmv() {
        return crmv;
    }

    public void setCrmv(String crmv) {
        this.crmv = crmv;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }
}
