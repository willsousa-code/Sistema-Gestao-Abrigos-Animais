package br.ufc.crateus.abrigo.model.notificacao;

import br.ufc.crateus.abrigo.interfaces.Identificavel;
import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.util.GeradorId;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Mensagem exibida na tela de notificações.
 * <p>
 * Pode ir para um usuário específico, para todos de um perfil ou para todos.
 * Cada usuário marca a notificação como lida de forma independente.
 */
public class Notificacao implements Identificavel {

    private final int id;
    private final String titulo;
    private final String mensagem;
    private final TipoNotificacao tipo;
    private final LocalDateTime dataHora;
    /** Destinatário específico (opcional). */
    private final Usuario destinatario;
    /** Perfil destinatário (opcional). Se os dois forem nulos, vale para todos. */
    private final TipoUsuario perfilDestino;
    private final Set<Integer> lidaPor;

    public Notificacao(String titulo, String mensagem, TipoNotificacao tipo,
                       Usuario destinatario, TipoUsuario perfilDestino) {
        this.id = GeradorId.proximo(Notificacao.class);
        this.titulo = titulo;
        this.mensagem = mensagem;
        this.tipo = tipo;
        this.destinatario = destinatario;
        this.perfilDestino = perfilDestino;
        this.dataHora = LocalDateTime.now();
        this.lidaPor = new HashSet<>();
    }

    public boolean isDestinadaA(Usuario usuario) {
        if (usuario == null) {
            return false;
        }
        if (destinatario != null) {
            return destinatario.equals(usuario);
        }
        return perfilDestino == null || perfilDestino == usuario.getTipo();
    }

    public boolean isLidaPor(Usuario usuario) {
        return usuario != null && lidaPor.contains(usuario.getId());
    }

    public void marcarComoLida(Usuario usuario) {
        if (usuario != null) {
            lidaPor.add(usuario.getId());
        }
    }

    public String getPublico() {
        if (destinatario != null) {
            return destinatario.getNome();
        }
        return perfilDestino == null ? "Todos" : perfilDestino.getDescricao() + "s";
    }

    @Override
    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getMensagem() {
        return mensagem;
    }

    public TipoNotificacao getTipo() {
        return tipo;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public Usuario getDestinatario() {
        return destinatario;
    }

    public TipoUsuario getPerfilDestino() {
        return perfilDestino;
    }
}
