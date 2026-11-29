package br.ufc.crateus.abrigo.model.usuario;

import java.util.EnumSet;
import java.util.Set;

/**
 * Administrador do abrigo: gerencia animais, usuários, adoções e eventos.
 * Pode consultar o histórico médico, mas não pode alterá-lo (regra 4).
 */
public class Administrador extends Usuario {

    private static final Set<Permissao> PERMISSOES = EnumSet.of(
            Permissao.VISUALIZAR_ANIMAIS,
            Permissao.CONSULTAR_HISTORICO_MEDICO,
            Permissao.CADASTRAR_ANIMAL,
            Permissao.EDITAR_ANIMAL,
            Permissao.REMOVER_ANIMAL,
            Permissao.GERENCIAR_USUARIOS,
            Permissao.GERENCIAR_CANDIDATOS,
            Permissao.APROVAR_ADOCAO,
            Permissao.GERENCIAR_EVENTOS,
            Permissao.VER_RELATORIOS,
            Permissao.VER_ESTATISTICAS,
            Permissao.GERENCIAR_ABRIGO,
            Permissao.ENVIAR_AVISO);

    private String cargo;

    public Administrador(String nome, String email, String senha, String telefone, String cargo) {
        super(nome, email, senha, telefone);
        this.cargo = cargo;
    }

    @Override
    public TipoUsuario getTipo() {
        return TipoUsuario.ADMINISTRADOR;
    }

    @Override
    protected Set<Permissao> definirPermissoes() {
        return PERMISSOES;
    }

    @Override
    public String getDetalhePerfil() {
        return "Cargo: " + (cargo == null || cargo.isBlank() ? "Administrador" : cargo);
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }
}
