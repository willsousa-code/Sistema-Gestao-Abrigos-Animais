package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.exception.PermissaoNegadaException;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.Usuario;


public final class ControleAcesso {

    private ControleAcesso() {
    }

    public static void exigirLogin(Usuario usuario) throws PermissaoNegadaException {
        if (usuario == null) {
            throw new PermissaoNegadaException("É necessário fazer login para realizar esta operação.");
        }
        if (!usuario.isAtivo()) {
            throw new PermissaoNegadaException("A conta de " + usuario.getNome() + " está desativada.");
        }
    }

    
    public static void exigir(Usuario usuario, Permissao permissao) throws PermissaoNegadaException {
        exigirLogin(usuario);
        if (!usuario.possuiPermissao(permissao)) {
            throw new PermissaoNegadaException("O perfil " + usuario.getTipo().getDescricao()
                    + " não tem permissão para: " + permissao.getDescricao().toLowerCase() + ".");
        }
    }

   
    public static void exigirAlguma(Usuario usuario, Permissao... permissoes) throws PermissaoNegadaException {
        exigirLogin(usuario);
        for (Permissao permissao : permissoes) {
            if (usuario.possuiPermissao(permissao)) {
                return;
            }
        }
        throw new PermissaoNegadaException("O perfil " + usuario.getTipo().getDescricao()
                + " não tem permissão para esta operação.");
    }

    
    public static <T extends Usuario> T exigir(Usuario usuario, Permissao permissao, Class<T> tipo)
            throws PermissaoNegadaException {
        exigir(usuario, permissao);
        if (!tipo.isInstance(usuario)) {
            throw new PermissaoNegadaException("Operação exclusiva do perfil " + tipo.getSimpleName() + ".");
        }
        return tipo.cast(usuario);
    }
}
