package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.relatorio.Estatisticas;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.CartaoIndicador;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.GraficoBarras;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;


public class TelaEstatisticas extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final CartaoIndicador cadastrados = new CartaoIndicador("Animais cadastrados", "0", Tema.PRIMARIA);
    private final CartaoIndicador adotados = new CartaoIndicador("Animais adotados", "0", Tema.INFO);
    private final CartaoIndicador tratamento = new CartaoIndicador("Animais em tratamento", "0", Tema.ALERTA);
    private final CartaoIndicador voluntarios = new CartaoIndicador("Voluntários ativos", "0", Tema.SECUNDARIA);
    private final CartaoIndicador veterinarios = new CartaoIndicador("Veterinários ativos", "0", Tema.SECUNDARIA);
    private final CartaoIndicador taxa = new CartaoIndicador("Taxa de adoção", "0%", Tema.SUCESSO);
    private final CartaoIndicador disponiveis = new CartaoIndicador("Disponíveis para adoção", "0", Tema.SUCESSO);
    private final CartaoIndicador pendentes = new CartaoIndicador("Solicitações pendentes", "0", Tema.ALERTA);
    private final CartaoIndicador devolucoes = new CartaoIndicador("Devoluções", "0", Tema.ERRO);
    private final CartaoIndicador eventos = new CartaoIndicador("Eventos realizados", "0", Tema.PRIMARIA_ESCURA);
    private final GraficoBarras porEspecie = new GraficoBarras("Animais por espécie", Tema.PRIMARIA, "");
    private final GraficoBarras adocoesMes = new GraficoBarras("Adoções por mês", Tema.SECUNDARIA, "");
    private final GraficoBarras taxaMensal = new GraficoBarras("Taxa de adoção mensal", Tema.SUCESSO, "%");

    public TelaEstatisticas(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 14));
        this.sistema = sistema;
        this.usuario = usuario;
        setOpaque(false);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Estatísticas gerais", "Indicadores calculados em tempo real a partir dos registros."),
                BorderLayout.WEST);
        topo.add(new Botao("Atualizar", Tema.SECUNDARIA, true).aoClicar(e -> atualizar()), BorderLayout.EAST);

        JPanel cartoes = new JPanel(new GridLayout(2, 5, 12, 12));
        cartoes.setOpaque(false);
        for (CartaoIndicador cartao : new CartaoIndicador[]{cadastrados, adotados, tratamento, voluntarios,
                veterinarios, taxa, disponiveis, pendentes, devolucoes, eventos}) {
            cartoes.add(cartao);
        }
        JPanel norte = new JPanel(new BorderLayout(0, 6));
        norte.setOpaque(false);
        norte.add(topo, BorderLayout.NORTH);
        norte.add(cartoes, BorderLayout.CENTER);
        add(norte, BorderLayout.NORTH);

        JPanel graficos = new JPanel(new GridLayout(1, 3, 12, 0));
        graficos.setOpaque(false);
        graficos.add(porEspecie);
        graficos.add(adocoesMes);
        graficos.add(taxaMensal);
        add(graficos, BorderLayout.CENTER);
    }

    @Override
    public void atualizar() {
        Componentes.executarComResultado(this, () -> sistema.relatorios().obterEstatisticas(usuario), this::exibir);
    }

    private void exibir(Estatisticas e) {
        cadastrados.setValor(String.valueOf(e.getAnimaisCadastrados()));
        adotados.setValor(String.valueOf(e.getAnimaisAdotados()));
        tratamento.setValor(e.getAnimaisEmTratamento() + (e.getAnimaisCriticos() > 0
                ? "  (" + e.getAnimaisCriticos() + " crít.)" : ""));
        voluntarios.setValor(String.format("%02d", e.getVoluntariosAtivos()));
        veterinarios.setValor(String.format("%02d", e.getVeterinariosAtivos()));
        taxa.setValor(String.format("%.0f%%", e.getTaxaAdocao()));
        disponiveis.setValor(String.valueOf(e.getAnimaisDisponiveis()));
        pendentes.setValor(String.valueOf(e.getSolicitacoesPendentes()));
        devolucoes.setValor(String.valueOf(e.getDevolucoes()));
        eventos.setValor(String.valueOf(e.getEventosRealizados()));

        Map<String, Integer> especies = new LinkedHashMap<>();
        e.getAnimaisPorEspecie().forEach((especie, qtd) -> especies.put(especie.getDescricao(), qtd));
        porEspecie.setDados(especies);
        Map<String, Integer> adocoes = new LinkedHashMap<>();
        e.getAdocoesPorMes().forEach((mes, qtd) -> adocoes.put(DataUtil.formatarCurto(mes), qtd));
        adocoesMes.setDados(adocoes);
        Map<String, Double> taxas = new LinkedHashMap<>();
        e.getTaxaMensal().forEach((mes, valor) -> taxas.put(DataUtil.formatarCurto(mes), Math.round(valor * 10) / 10.0));
        taxaMensal.setDados(taxas);
    }
}
