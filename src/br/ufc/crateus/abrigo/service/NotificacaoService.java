package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.exception.EntidadeNaoEncontradaException;
import br.ufc.crateus.abrigo.model.notificacao.Notificacao;
import br.ufc.crateus.abrigo.model.notificacao.TipoNotificacao;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.repository.NotificacaoRepository;
import br.ufc.crateus.abrigo.util.Validador;

import java.util.List;


public class NotificacaoService {

    private final NotificacaoRepository repositorio;

    public NotificacaoService(NotificacaoRepository repositorio) {
        this.repositorio = repositorio;
    }

   

    public Notificacao notificarTodos(String titulo, String mensagem, TipoNotificacao tipo) {
        return repositorio.salvar(new Notificacao(titulo, mensagem, tipo, null, null));
    }

    public Notificacao notificarPerfil(TipoUsuario perfil, String titulo, String mensagem, TipoNotificacao tipo) {
        return repositorio.salvar(new Notificacao(titulo, mensagem, tipo, null, perfil));
    }

    public Notificacao notificarUsuario(Usuario usuario, String titulo, String mensagem, TipoNotificacao tipo) {
        if (usuario == null) {
            return null;
        }
        return repositorio.salvar(new Notificacao(titulo, mensagem, tipo, usuario, null));
    }

    
    public Notificacao enviarAvisoGeral(Usuario executor, String titulo, String mensagem, TipoUsuario perfil)
            throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.ENVIAR_AVISO);
        Validador.obrigatorios("Título", titulo, "Mensagem", mensagem);
        return repositorio.salvar(new Notificacao(titulo.trim(), mensagem.trim(), TipoNotificacao.AVISO_GERAL,
                null, perfil));
    }

    
    public List<Notificacao> listarPara(Usuario usuario) {
        return repositorio.listarPara(usuario);
    }

    public int contarNaoLidas(Usuario usuario) {
        return (int) repositorio.listarPara(usuario).stream().filter(n -> !n.isLidaPor(usuario)).count();
    }

    public void marcarComoLida(Usuario usuario, int notificacaoId) throws AbrigoException {
        ControleAcesso.exigirLogin(usuario);
        Notificacao notificacao = repositorio.buscarPorId(notificacaoId)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Notificação", notificacaoId));
        notificacao.marcarComoLida(usuario);
    }

    public void marcarTodasComoLidas(Usuario usuario) throws AbrigoException {
        ControleAcesso.exigirLogin(usuario);
        repositorio.listarPara(usuario).forEach(n -> n.marcarComoLida(usuario));
    }
}
