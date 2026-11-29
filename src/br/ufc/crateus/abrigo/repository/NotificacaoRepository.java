package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.model.notificacao.Notificacao;
import br.ufc.crateus.abrigo.model.usuario.Usuario;

import java.util.Comparator;
import java.util.List;


public class NotificacaoRepository extends RepositorioEmMemoria<Notificacao> {

   
    public List<Notificacao> listarPara(Usuario usuario) {
        List<Notificacao> lista = filtrar(n -> n.isDestinadaA(usuario));
        lista.sort(Comparator.comparing(Notificacao::getDataHora).thenComparing(Notificacao::getId).reversed());
        return lista;
    }
}
