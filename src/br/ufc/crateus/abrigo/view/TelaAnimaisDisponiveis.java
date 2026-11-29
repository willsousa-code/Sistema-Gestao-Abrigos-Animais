package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.adocao.Candidato;
import br.ufc.crateus.abrigo.model.adocao.ResultadoCompatibilidade;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.Especie;
import br.ufc.crateus.abrigo.model.animal.Porte;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.ModeloTabela;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Optional;


public class TelaAnimaisDisponiveis extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient JanelaPrincipal janela;
    private final transient Sistema sistema;
    private final transient Usuario usuario;

    private final JTextField pesquisa = Componentes.campo(16);
    private final JTextField raca = Componentes.campo(10);
    private final JComboBox<Object> porte = Componentes.combo("Todos os portes", (Object[]) Porte.values());
    private final JToggleButton[] especies = new JToggleButton[4];
    private Especie especieSelecionada;
    private final JLabel resumo = Componentes.textoSuave("");
    private final ModeloTabela<Animal> modelo = new ModeloTabela<>(
            new String[]{"ID", "Nome", "Espécie", "Raça", "Idade", "Porte", "Saúde", "Status"},
            a -> new Object[]{a.getId(), a.getNome(), a.getEspecie(), a.getRaca(), a.getIdadeFormatada(),
                    a.getPorte(), a.getEstadoSaude(), a.getStatusAdocao()});
    private final JTable tabela = Componentes.tabela(modelo);

    public TelaAnimaisDisponiveis(JanelaPrincipal janela, Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 12));
        this.janela = janela;
        this.sistema = sistema;
        this.usuario = usuario;
        setOpaque(false);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Animais disponíveis",
                "Conheça os animais que estão esperando por um lar. Dê dois cliques para ver os detalhes."),
                BorderLayout.NORTH);
        topo.add(criarFiltros(), BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);

        tabela.getColumnModel().getColumn(0).setMaxWidth(50);
        PainelClinico.larguras(tabela, 45, 120, 80, 150, 120, 90, 140, 130);
        Componentes.duploClique(tabela, this::verDetalhes);
        add(Componentes.rolagem(tabela), BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        Botao detalhes = new Botao("Ver detalhes", Tema.SECUNDARIA).aoClicar(e -> verDetalhes());
        Botao solicitar = new Botao("Solicitar adoção", Tema.PRIMARIA).aoClicar(e -> solicitar());
        JPanel botoes = Componentes.linhaBotoes(detalhes, solicitar);
        if (usuario instanceof Voluntario) {
            botoes.add(new Botao("Recomendados para mim", Tema.PRIMARIA_ESCURA, true).aoClicar(e -> recomendar()));
        }
        rodape.add(botoes, BorderLayout.WEST);
        rodape.add(resumo, BorderLayout.EAST);
        add(rodape, BorderLayout.SOUTH);
        atualizar();
    }

    private JPanel criarFiltros() {
        JPanel filtros = Componentes.cartao(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filtros.setBorder(Componentes.bordaCartao(10));
        filtros.add(Componentes.texto("Pesquisar:"));
        filtros.add(pesquisa);
        filtros.add(Componentes.texto("  Espécie:"));
        ButtonGroup grupo = new ButtonGroup();
        String[] rotulos = {"Todos", "Cão", "Gato", "Outros"};
        Especie[] valores = {null, Especie.CAO, Especie.GATO, Especie.OUTRO};
        for (int i = 0; i < rotulos.length; i++) {
            JToggleButton botao = new JToggleButton(rotulos[i], i == 0);
            botao.setFocusPainted(false);
            botao.setFont(Tema.FONTE_NEGRITO);
            botao.setPreferredSize(new Dimension(82, 32));
            botao.setBorder(BorderFactory.createLineBorder(Tema.PRIMARIA));
            Especie valor = valores[i];
            botao.addActionListener(e -> {
                especieSelecionada = valor;
                pintarEspecies();
                atualizar();
            });
            grupo.add(botao);
            especies[i] = botao;
            filtros.add(botao);
        }
        filtros.add(Componentes.texto("  Raça:"));
        filtros.add(raca);
        filtros.add(porte);
        Botao limpar = new Botao("Limpar", Tema.TEXTO_SUAVE, true).aoClicar(e -> limpar());
        filtros.add(limpar);

        DocumentListener ouvinte = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                atualizar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                atualizar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                atualizar();
            }
        };
        pesquisa.getDocument().addDocumentListener(ouvinte);
        raca.getDocument().addDocumentListener(ouvinte);
        porte.addActionListener(e -> atualizar());
        pintarEspecies();
        return filtros;
    }

    private void pintarEspecies() {
        for (JToggleButton botao : especies) {
            botao.setBackground(botao.isSelected() ? Tema.PRIMARIA : Tema.SUPERFICIE);
            botao.setForeground(botao.isSelected() ? Tema.TEXTO : Tema.PRIMARIA_ESCURA);
            botao.setBorder(BorderFactory.createLineBorder(Tema.PRIMARIA, botao.isSelected() ? 2 : 1));
        }
    }

    private void limpar() {
        pesquisa.setText("");
        raca.setText("");
        porte.setSelectedIndex(0);
        especieSelecionada = null;
        especies[0].setSelected(true);
        pintarEspecies();
        atualizar();
    }

    @Override
    public void atualizar() {
        List<Animal> animais = sistema.animais().pesquisar(pesquisa.getText(), especieSelecionada, raca.getText(),
                Componentes.selecionado(porte, Porte.class), null, null, true);
        modelo.setItens(animais);
        resumo.setText(animais.size() + " animal(is) encontrado(s)");
    }

    private Animal selecionado() {
        Animal animal = modelo.getItem(Componentes.linhaSelecionada(tabela));
        if (animal == null) {
            Componentes.mostrarErro(this, "Selecione um animal na lista.");
        }
        return animal;
    }

    private void verDetalhes() {
        Animal animal = selecionado();
        if (animal != null) {
            TelaDetalhesAnimal.exibir(this, sistema, usuario, animal, () -> solicitar(animal));
            atualizar();
        }
    }

    private void solicitar() {
        Animal animal = selecionado();
        if (animal != null) {
            solicitar(animal);
        }
    }

    private void solicitar(Animal animal) {
        if (usuario == null) {
            if (Componentes.confirmar(this, "Para solicitar a adoção de " + animal.getNome()
                    + " é preciso entrar como voluntário. Deseja fazer login agora?")) {
                janela.mostrarLogin(null);
            }
            return;
        }
        if (AcoesAdocao.solicitar(this, sistema, usuario, animal)) {
            atualizar();
        }
    }

    private void recomendar() {
        Optional<Candidato> perfil = sistema.adocoes().obterPerfilAdotante((Voluntario) usuario);
        Candidato candidato = perfil.orElseGet(() -> AcoesAdocao.editarPerfil(this, sistema, usuario));
        if (candidato == null) {
            return;
        }
        List<ResultadoCompatibilidade> sugestoes = sistema.compatibilidade().sugerirAnimais(candidato, 5);
        StringBuilder sb = new StringBuilder("<html><div style='width:420px'><b>Animais mais compatíveis com o seu perfil</b><br>"
                + "<span style='color:#7A716A'>" + candidato.getResumoPreferencias() + "</span><br><br>");
        for (ResultadoCompatibilidade r : sugestoes) {
            sb.append("<b>").append(r.getAnimal().getNome()).append("</b> (").append(r.getAnimal().getEspecie())
                    .append(", ").append(r.getAnimal().getPorte()).append(") - <b style='color:#2A9D8F'>")
                    .append(r.getPontuacao()).append("%</b> ").append(r.getClassificacao()).append("<br>");
        }
        sb.append("</div></html>");
        JOptionPane.showMessageDialog(this, sb.toString(), "Recomendados para mim", JOptionPane.INFORMATION_MESSAGE);
    }
}
