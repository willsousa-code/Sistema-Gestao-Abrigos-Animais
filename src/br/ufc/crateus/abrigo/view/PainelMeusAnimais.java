package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.ModeloTabela;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;


public class PainelMeusAnimais extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final ModeloTabela<Animal> modelo = new ModeloTabela<>(
            new String[]{"ID", "Nome", "Espécie", "Idade", "Estado de saúde", "Situação clínica", "Resgate", "Status"},
            a -> new Object[]{a.getId(), a.getNome(), a.getEspecie(), a.getIdadeFormatada(), a.getEstadoSaude(),
                    a.getDescricaoSaude(), DataUtil.formatar(a.getDataResgate()), a.getStatusAdocao()});
    private final JTable tabela = Componentes.tabela(modelo);

    public PainelMeusAnimais(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 12));
        this.sistema = sistema;
        this.usuario = usuario;
        setOpaque(false);
        add(Componentes.cabecalho("Meus animais",
                "Animais que você acompanha. Atualizações de saúde chegam nas suas notificações."), BorderLayout.NORTH);
        tabela.getColumnModel().getColumn(0).setMaxWidth(50);
        Componentes.duploClique(tabela, this::detalhes);
        add(Componentes.rolagem(tabela), BorderLayout.CENTER);
        add(Componentes.linhaBotoes(new Botao("Ver detalhes", Tema.SECUNDARIA).aoClicar(e -> detalhes())),
                BorderLayout.SOUTH);
    }

    @Override
    public void atualizar() {
        modelo.setItens(sistema.animais().listarPorResponsavel((Voluntario) usuario));
    }

    private void detalhes() {
        Animal animal = modelo.getItem(Componentes.linhaSelecionada(tabela));
        if (animal == null) {
            Componentes.mostrarErro(this, "Selecione um animal.");
            return;
        }
        TelaDetalhesAnimal.exibir(this, sistema, usuario, animal, null);
    }
}
