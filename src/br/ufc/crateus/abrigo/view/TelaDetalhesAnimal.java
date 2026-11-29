package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.LogoPata;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;


public final class TelaDetalhesAnimal extends JDialog {

    private static final long serialVersionUID = 1L;

    private TelaDetalhesAnimal(Window dono, Sistema sistema, Usuario usuario, Animal animal, Runnable aoSolicitar) {
        super(dono, "Detalhes do animal", ModalityType.APPLICATION_MODAL);
        JPanel painel = new JPanel(new BorderLayout(0, 16));
        painel.setBackground(Tema.FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JPanel topo = new JPanel(new BorderLayout(14, 0));
        topo.setOpaque(false);
        topo.add(new LogoPata(58, Tema.PRIMARIA), BorderLayout.WEST);
        JPanel nomes = new JPanel(new BorderLayout());
        nomes.setOpaque(false);
        JLabel nome = Componentes.titulo(animal.getNome());
        nome.setFont(Tema.FONTE_TITULO_GRANDE);
        nomes.add(nome, BorderLayout.NORTH);
        nomes.add(Componentes.textoSuave(animal.getEspecie() + " • " + animal.getRaca() + " • " + animal.getSexo()
                + " • ID #" + animal.getId()), BorderLayout.SOUTH);
        topo.add(nomes, BorderLayout.CENTER);
        JLabel status = new JLabel("  " + animal.getStatusAdocao().getDescricao() + "  ");
        status.setOpaque(true);
        status.setFont(Tema.FONTE_NEGRITO);
        status.setForeground(Color.WHITE);
        status.setBackground(Componentes.corDoTexto(animal.getStatusAdocao().getDescricao()));
        status.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        topo.add(status, BorderLayout.EAST);
        painel.add(topo, BorderLayout.NORTH);

       
        JPanel dados = Componentes.cartao(new GridBagLayout());
        int linha = 0;
        linha = item(dados, linha, "Espécie", animal.getEspecie().getDescricao());
        linha = item(dados, linha, "Raça", animal.getRaca());
        linha = item(dados, linha, "Idade", animal.getIdadeFormatada());
        linha = item(dados, linha, "Porte", animal.getPorte().getDescricao());
        linha = item(dados, linha, "Temperamento", animal.getTemperamento().getDescricao());
        linha = item(dados, linha, "Castrado(a)", animal.isCastrado() ? "Sim" : "Não");
        linha = item(dados, linha, "Estado de saúde", animal.getEstadoSaude().getDescricao());
        linha = item(dados, linha, "Situação clínica", animal.getDescricaoSaude());
        linha = item(dados, linha, "Data do resgate", DataUtil.formatar(animal.getDataResgate()));
        linha = item(dados, linha, "Local do resgate", animal.getLocalResgate());
        linha = item(dados, linha, "Status", animal.getStatusAdocao().getDescricao()
                + (animal.getStatusAdocao() == br.ufc.crateus.abrigo.model.animal.StatusAdocao.DISPONIVEL ? " para adoção" : ""));
        linha = item(dados, linha, "Voluntário responsável", animal.getVoluntarioResponsavel() == null ? "-"
                : animal.getVoluntarioResponsavel().getNome());
        item(dados, linha, "Observações", animal.getObservacoes());
        painel.add(dados, BorderLayout.CENTER);

       
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        if (usuario != null && usuario.possuiPermissao(Permissao.CONSULTAR_HISTORICO_MEDICO)) {
            botoes.add(new Botao("Histórico médico", Tema.SECUNDARIA, true)
                    .aoClicar(e -> DialogoHistoricoMedico.exibir(this, sistema, usuario, animal)));
        }
        if (aoSolicitar != null && animal.isDisponivelParaAdocao()
                && (usuario == null || usuario.possuiPermissao(Permissao.SOLICITAR_ADOCAO))) {
            botoes.add(new Botao("Solicitar adoção", Tema.PRIMARIA).aoClicar(e -> {
                dispose();
                aoSolicitar.run();
            }));
        }
        botoes.add(new Botao("Voltar", Tema.TEXTO_SUAVE, true).aoClicar(e -> dispose()));
        painel.add(botoes, BorderLayout.SOUTH);

        setContentPane(painel);
        pack();
        setSize(Math.max(getWidth(), 560), getHeight());
        setLocationRelativeTo(dono);
    }

    private static int item(JPanel painel, int linha, String rotulo, String valor) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = linha;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(4, 0, 4, 16);
        JLabel label = Componentes.textoSuave(rotulo);
        painel.add(label, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        JLabel texto = Componentes.texto("<html><div style='width:300px'>"
                + (valor == null || valor.isBlank() ? "-" : valor) + "</div></html>");
        if (rotulo.equals("Estado de saúde") || rotulo.equals("Status")) {
            texto.setForeground(Componentes.corDoTexto(valor.replace(" para adoção", "")));
            texto.setFont(Tema.FONTE_NEGRITO);
        }
        painel.add(texto, c);
        return linha + 1;
    }

    public static void exibir(Component pai, Sistema sistema, Usuario usuario, Animal animal, Runnable aoSolicitar) {
        Window dono = pai instanceof Window w ? w : SwingUtilities.getWindowAncestor(pai);
        new TelaDetalhesAnimal(dono, sistema, usuario, animal, aoSolicitar).setVisible(true);
    }
}
