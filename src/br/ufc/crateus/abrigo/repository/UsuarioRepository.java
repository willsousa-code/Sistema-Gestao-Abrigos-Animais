package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.model.usuario.Usuario;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class UsuarioRepository extends RepositorioEmMemoria<Usuario> {

    public Optional<Usuario> buscarPorEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        return filtrar(u -> u.getEmail().equalsIgnoreCase(email.trim())).stream().findFirst();
    }

    public List<Usuario> listarPorTipo(TipoUsuario tipo) {
        return filtrar(u -> u.getTipo() == tipo);
    }

    /** Lista já convertida para a subclasse desejada (ex.: Voluntario.class). */
    public <T extends Usuario> List<T> listar(Class<T> classe) {
        List<T> resultado = new ArrayList<>();
        for (Usuario usuario : listarTodos()) {
            if (classe.isInstance(usuario)) {
                resultado.add(classe.cast(usuario));
            }
        }
        return resultado;
    }
}
