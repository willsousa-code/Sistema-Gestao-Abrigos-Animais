package br.ufc.crateus.abrigo.view.area;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.model.adocao.SolicitacaoAdocao;
import br.ufc.crateus.abrigo.model.atividade.Inscricao;
import br.ufc.crateus.abrigo.model.atividade.StatusInscricao;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.view.JanelaPrincipal;
import br.ufc.crateus.abrigo.view.PainelHistoricoParticipacao;
import br.ufc.crateus.abrigo.view.PainelMeusAnimais;
import br.ufc.crateus.abrigo.view.PainelMinhasSolicitacoes;
import br.ufc.crateus.abrigo.view.PainelSolicitarAdocao;
import br.ufc.crateus.abrigo.view.TelaAnimaisDisponiveis;
import br.ufc.crateus.abrigo.view.TelaEventos;
import br.ufc.crateus.abrigo.view.componentes.CartaoIndicador;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import java.util.List;

/** Área do Voluntário (menu do protótipo + "Meus animais" e "Meu perfil"). */
public class AreaVoluntario extends AreaUsuario {

    private static final long serialVersionUID = 1L;

    public AreaVoluntario(JanelaPrincipal janela, Sistema sistema, Usuario usuario) {
        super(janela, sistema, usuario);
    }

    @Override
    public String getTituloArea() {
        return "Área do Voluntário";
    }

    @Override
    protected void registrarMenu() {
        adicionarItem("1  Animais disponíveis", new TelaAnimaisDisponiveis(janela, sistema, usuario));
        adicionarItem("2  Solicitar adoção", new PainelSolicitarAdocao(sistema, usuario));
        adicionarItem("3  Minhas solicitações", new PainelMinhasSolicitacoes(sistema, usuario));
        adicionarItem("4  Participar de eventos", new TelaEventos(sistema, usuario));
        adicionarItem("5  Histórico de participações", new PainelHistoricoParticipacao(sistema, usuario));
        adicionarItem("Meus animais", new PainelMeusAnimais(sistema, usuario));
    }

    @Override
    public List<CartaoIndicador> criarIndicadores() {
        int pendentes = 0;
        int participacoes = 0;
        int inscricoesFuturas = 0;
        try {
            List<SolicitacaoAdocao> solicitacoes = sistema.adocoes().minhasSolicitacoes(usuario);
            pendentes = (int) solicitacoes.stream().filter(SolicitacaoAdocao::isPendente).count();
            List<Inscricao> historico = sistema.atividades().historicoParticipacao(usuario);
            participacoes = (int) historico.stream().filter(i -> i.getStatus() == StatusInscricao.PARTICIPOU).count();
            inscricoesFuturas = (int) historico.stream()
                    .filter(i -> i.getStatus() == StatusInscricao.CONFIRMADA && i.getAtividade().isFuturo()).count();
        } catch (AbrigoException ignorada) {
            // indicadores ficam zerados
        }
        return List.of(
                new CartaoIndicador("Animais disponíveis", String.valueOf(sistema.animais().listarDisponiveis().size()),
                        Tema.PRIMARIA),
                new CartaoIndicador("Sob minha responsabilidade",
                        String.valueOf(sistema.animais().listarPorResponsavel((Voluntario) usuario).size()), Tema.SECUNDARIA),
                new CartaoIndicador("Solicitações pendentes", String.valueOf(pendentes), Tema.ALERTA),
                new CartaoIndicador("Próximas inscrições", String.valueOf(inscricoesFuturas), Tema.INFO),
                new CartaoIndicador("Participações", String.valueOf(participacoes), Tema.SUCESSO));
    }
}
