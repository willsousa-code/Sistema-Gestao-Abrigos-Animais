package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;


public class PainelRelatorioMedico extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final JComboBox<Animal> animais = new JComboBox<>();
    private final VisorRelatorio visor;

    public PainelRelatorioMedico(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 12));
        this.sistema = sistema;
        this.usuario = usuario;
        this.visor = new VisorRelatorio(sistema);
        setOpaque(false);
        JPanel topo = new JPanel(new BorderLayout(0, 8));
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Emitir relatório médico",
                "Gere o prontuário completo de um animal ou o panorama de saúde do abrigo."), BorderLayout.NORTH);
        JPanel opcoes = Componentes.cartao(new FlowLayout(FlowLayout.LEFT, 10, 2));
        opcoes.setBorder(Componentes.bordaCartao(8));
        animais.setFont(Tema.FONTE_NORMAL);
        opcoes.add(Componentes.texto("Animal:"));
        opcoes.add(animais);
        opcoes.add(new Botao("Relatório do animal", Tema.PRIMARIA).aoClicar(e -> individual()));
        opcoes.add(new Botao("Relatório geral de saúde", Tema.SECUNDARIA).aoClicar(e ->
                Componentes.executarComResultado(this, () -> sistema.relatorios().gerarRelatorioGeralSaude(usuario),
                        visor::exibir)));
        topo.add(opcoes, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);
        add(visor, BorderLayout.CENTER);
    }

    @Override
    public void atualizar() {
        Object selecionado = animais.getSelectedItem();
        animais.setModel(new DefaultComboBoxModel<>(sistema.animais().listarTodos().toArray(new Animal[0])));
        if (selecionado != null) {
            animais.setSelectedItem(selecionado);
        }
    }

    private void individual() {
        Animal animal = (Animal) animais.getSelectedItem();
        if (animal == null) {
            Componentes.mostrarErro(this, "Selecione um animal.");
            return;
        }
        Componentes.executarComResultado(this, () -> sistema.relatorios().gerarRelatorioSaude(usuario, animal.getId()),
                visor::exibir);
    }
}
