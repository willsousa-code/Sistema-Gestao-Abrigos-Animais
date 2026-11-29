package br.ufc.crateus.abrigo.view.area;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.model.relatorio.Estatisticas;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.view.JanelaPrincipal;
import br.ufc.crateus.abrigo.view.PainelGestaoAnimais;
import br.ufc.crateus.abrigo.view.PainelInfoAbrigo;
import br.ufc.crateus.abrigo.view.PainelUsuarios;
import br.ufc.crateus.abrigo.view.TelaAdocoes;
import br.ufc.crateus.abrigo.view.TelaEstatisticas;
import br.ufc.crateus.abrigo.view.TelaEventos;
import br.ufc.crateus.abrigo.view.TelaRelatorios;
import br.ufc.crateus.abrigo.view.componentes.CartaoIndicador;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import java.util.List;


public class AreaAdministrador extends AreaUsuario {

    private static final long serialVersionUID = 1L;

    public AreaAdministrador(JanelaPrincipal janela, Sistema sistema, Usuario usuario) {
        super(janela, sistema, usuario);
    }

    @Override
    public String getTituloArea() {
        return "Área do Administrador";
    }

    @Override
    protected void registrarMenu() {
        adicionarItem("1  Gerenciar animais", new PainelGestaoAnimais(sistema, usuario));
        adicionarItem("2  Gerenciar usuários", new PainelUsuarios(sistema, usuario));
        adicionarItem("3  Aprovar adoções", new TelaAdocoes(sistema, usuario));
        adicionarItem("4  Gerenciar eventos", new TelaEventos(sistema, usuario));
        adicionarItem("5  Relatórios", new TelaRelatorios(sistema, usuario));
        adicionarItem("6  Estatísticas", new TelaEstatisticas(sistema, usuario));
        adicionarItem("Informações do abrigo", new PainelInfoAbrigo(sistema, usuario));
    }

    @Override
    public List<CartaoIndicador> criarIndicadores() {
        try {
            Estatisticas e = sistema.relatorios().obterEstatisticas(usuario);
            return List.of(
                    new CartaoIndicador("Animais cadastrados", String.valueOf(e.getAnimaisCadastrados()), Tema.PRIMARIA),
                    new CartaoIndicador("Disponíveis", String.valueOf(e.getAnimaisDisponiveis()), Tema.SUCESSO),
                    new CartaoIndicador("Solicitações pendentes", String.valueOf(e.getSolicitacoesPendentes()), Tema.ALERTA),
                    new CartaoIndicador("Em tratamento", String.valueOf(e.getAnimaisEmTratamento()), Tema.ERRO),
                    new CartaoIndicador("Taxa de adoção", String.format("%.0f%%", e.getTaxaAdocao()), Tema.INFO));
        } catch (AbrigoException ex) {
            return List.of();
        }
    }
}
