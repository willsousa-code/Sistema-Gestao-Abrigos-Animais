package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.Especie;
import br.ufc.crateus.abrigo.model.animal.EstadoSaude;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.ModeloTabela;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.function.BiPredicate;


public class PainelClinico extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final JTextField pesquisa = Componentes.campo(14);
    private final JComboBox<Object> especie = Componentes.combo("Todas as espécies", (Object[]) Especie.values());
    private final JComboBox<Object> estado = Componentes.combo("Todos os estados", (Object[]) EstadoSaude.values());
    private final ModeloTabela<Animal> modelo = new ModeloTabela<>(
            new String[]{"ID", "Nome", "Espécie", "Raça", "Idade", "Estado de saúde", "Situação clínica", "Resgate", "Status"},
            a -> new Object[]{a.getId(), a.getNome(), a.getEspecie(), a.getRaca(), a.getIdadeFormatada(),
                    a.getEstadoSaude(), a.getDescricaoSaude(), DataUtil.formatar(a.getDataResgate()), a.getStatusAdocao()});
    private final JTable tabela = Componentes.tabela(modelo);

    public PainelClinico(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 12));
        this.sistema = sistema;
        this.usuario = usuario;
        setOpaque(false);

        JPanel topo = new JPanel(new BorderLayout(0, 8));
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Consultar animais",
                "Selecione um animal e escolha a ação. Dê dois cliques para abrir o histórico médico."), BorderLayout.NORTH);
        JPanel filtros = Componentes.cartao(new FlowLayout(FlowLayout.LEFT, 10, 2));
        filtros.setBorder(Componentes.bordaCartao(8));
        filtros.add(Componentes.texto("Pesquisar:"));
        filtros.add(pesquisa);
        filtros.add(especie);
        filtros.add(estado);
        filtros.add(new Botao("Filtrar", Tema.SECUNDARIA).aoClicar(e -> atualizar()));
        pesquisa.addActionListener(e -> atualizar());
        especie.addActionListener(e -> atualizar());
        estado.addActionListener(e -> atualizar());
        topo.add(filtros, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);

        tabela.getColumnModel().getColumn(0).setMaxWidth(45);
        larguras(tabela, 45, 90, 70, 120, 100, 140, 260, 95, 115);
        Componentes.duploClique(tabela, () -> acao((p, a) -> {
            DialogoHistoricoMedico.exibir(p, sistema, usuario, a);
            return false;
        }));
        add(Componentes.rolagem(tabela), BorderLayout.CENTER);

        JPanel acoes = new JPanel(new GridLayout(2, 4, 8, 8));
        acoes.setOpaque(false);
        acoes.add(new Botao("Histórico médico", Tema.SECUNDARIA).aoClicar(e -> acao((p, a) -> {
            DialogoHistoricoMedico.exibir(p, sistema, usuario, a);
            return false;
        })));
        acoes.add(new Botao("Registrar atendimento", Tema.PRIMARIA)
                .aoClicar(e -> acao((p, a) -> AcoesSaude.registrarConsulta(p, sistema, usuario, a))));
        acoes.add(new Botao("Novo tratamento", Tema.PRIMARIA)
                .aoClicar(e -> acao((p, a) -> AcoesSaude.registrarTratamento(p, sistema, usuario, a))));
        acoes.add(new Botao("Registrar vacinação", Tema.PRIMARIA)
                .aoClicar(e -> acao((p, a) -> AcoesSaude.registrarVacina(p, sistema, usuario, a))));
        acoes.add(new Botao("Detalhes", Tema.SECUNDARIA, true).aoClicar(e -> acao((p, a) -> {
            TelaDetalhesAnimal.exibir(p, sistema, usuario, a, null);
            return false;
        })));
        acoes.add(new Botao("Atualizar estado de saúde", Tema.PRIMARIA_ESCURA, true)
                .aoClicar(e -> acao((p, a) -> AcoesSaude.atualizarEstado(p, sistema, usuario, a))));
        acoes.add(new Botao("Prescrever medicamento", Tema.PRIMARIA_ESCURA, true)
                .aoClicar(e -> acao((p, a) -> AcoesSaude.prescreverMedicamento(p, sistema, usuario, a))));
        acoes.add(new Botao("Registrar cirurgia", Tema.PRIMARIA_ESCURA, true)
                .aoClicar(e -> acao((p, a) -> AcoesSaude.registrarCirurgia(p, sistema, usuario, a))));
        add(acoes, BorderLayout.SOUTH);
    }

    /** Define as larguras preferidas das colunas, na ordem. */
    static void larguras(JTable tabela, int... valores) {
        for (int i = 0; i < valores.length && i < tabela.getColumnCount(); i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(valores[i]);
        }
    }

    @Override
    public void atualizar() {
        modelo.setItens(sistema.animais().pesquisar(pesquisa.getText(), Componentes.selecionado(especie, Especie.class),
                null, null, Componentes.selecionado(estado, EstadoSaude.class), null, false));
    }

   
    private void acao(BiPredicate<JPanel, Animal> operacao) {
        Animal animal = modelo.getItem(Componentes.linhaSelecionada(tabela));
        if (animal == null) {
            Componentes.mostrarErro(this, "Selecione um animal na lista.");
            return;
        }
        if (operacao.test(this, animal)) {
            atualizar();
        }
    }
}
