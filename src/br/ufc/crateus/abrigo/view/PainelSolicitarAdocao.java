package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.adocao.Candidato;
import br.ufc.crateus.abrigo.model.adocao.ResultadoCompatibilidade;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.ModeloTabela;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.util.List;
import java.util.Optional;


public class PainelSolicitarAdocao extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final JLabel perfil = Componentes.texto("");
    private final ModeloTabela<ResultadoCompatibilidade> modelo = new ModeloTabela<>(
            new String[]{"Compatibilidade", "Nível", "Animal", "Espécie", "Raça", "Idade", "Porte", "Status"},
            r -> new Object[]{r.getPontuacao() + "%", r.getClassificacao(), r.getAnimal().getNome(),
                    r.getAnimal().getEspecie(), r.getAnimal().getRaca(), r.getAnimal().getIdadeFormatada(),
                    r.getAnimal().getPorte(), r.getAnimal().getStatusAdocao()});
    private final JTable tabela = Componentes.tabela(modelo);

    public PainelSolicitarAdocao(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 12));
        this.sistema = sistema;
        this.usuario = usuario;
        setOpaque(false);

        JPanel topo = new JPanel(new BorderLayout(0, 10));
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Solicitar adoção",
                "Os animais aparecem em ordem de compatibilidade com o seu perfil de adotante."), BorderLayout.NORTH);
        JPanel cartaoPerfil = Componentes.cartao(new BorderLayout(12, 0));
        cartaoPerfil.add(perfil, BorderLayout.CENTER);
        cartaoPerfil.add(new Botao("Editar meu perfil", Tema.SECUNDARIA, true).aoClicar(e -> {
            AcoesAdocao.editarPerfil(this, sistema, usuario);
            atualizar();
        }), BorderLayout.EAST);
        topo.add(cartaoPerfil, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);

        Componentes.duploClique(tabela, this::detalhes);
        add(Componentes.rolagem(tabela), BorderLayout.CENTER);
        add(Componentes.linhaBotoes(
                new Botao("Solicitar adoção", Tema.PRIMARIA).aoClicar(e -> solicitar()),
                new Botao("Ver detalhes", Tema.SECUNDARIA, true).aoClicar(e -> detalhes()),
                new Botao("Por que essa pontuação?", Tema.TEXTO_SUAVE, true).aoClicar(e -> explicar())),
                BorderLayout.SOUTH);
    }

    @Override
    public void atualizar() {
        Optional<Candidato> candidato = sistema.adocoes().obterPerfilAdotante((Voluntario) usuario);
        if (candidato.isEmpty()) {
            perfil.setText("<html><b>Você ainda não tem perfil de adotante.</b><br>"
                    + "Preencha o perfil para ver a compatibilidade com cada animal.</html>");
            modelo.setItens(sistema.animais().listarDisponiveis().stream()
                    .map(a -> new ResultadoCompatibilidade(null, a, 0, List.of("Perfil não preenchido")))
                    .toList());
            return;
        }
        perfil.setText("<html><b>Meu perfil:</b> " + candidato.get().getResumoPreferencias() + "</html>");
        modelo.setItens(sistema.compatibilidade().sugerirAnimais(candidato.get(), Integer.MAX_VALUE));
    }

    private ResultadoCompatibilidade selecionado() {
        ResultadoCompatibilidade r = modelo.getItem(Componentes.linhaSelecionada(tabela));
        if (r == null) {
            Componentes.mostrarErro(this, "Selecione um animal na lista.");
        }
        return r;
    }

    private void solicitar() {
        ResultadoCompatibilidade r = selecionado();
        if (r != null && AcoesAdocao.solicitar(this, sistema, usuario, r.getAnimal())) {
            atualizar();
        }
    }

    private void detalhes() {
        ResultadoCompatibilidade r = selecionado();
        if (r != null) {
            Animal animal = r.getAnimal();
            TelaDetalhesAnimal.exibir(this, sistema, usuario, animal, () -> {
                if (AcoesAdocao.solicitar(this, sistema, usuario, animal)) {
                    atualizar();
                }
            });
        }
    }

    private void explicar() {
        ResultadoCompatibilidade r = selecionado();
        if (r != null) {
            Componentes.mostrarInfo(this, "Compatibilidade com " + r.getAnimal().getNome(),
                    r.getPontuacao() + "% (" + r.getClassificacao() + ")\n\n• "
                            + String.join("\n• ", r.getJustificativas()));
        }
    }
}
