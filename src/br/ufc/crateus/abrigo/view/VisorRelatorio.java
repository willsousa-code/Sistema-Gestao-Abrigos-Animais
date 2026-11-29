package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.relatorio.Relatorio;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.text.Normalizer;


public class VisorRelatorio extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final JTextArea texto = new JTextArea();
    private final JLabel titulo = Componentes.subtitulo("Escolha um relatório");
    private transient Relatorio atual;

    public VisorRelatorio(Sistema sistema) {
        super(new BorderLayout(0, 8));
        this.sistema = sistema;
        setOpaque(false);
        texto.setEditable(false);
        texto.setFont(Tema.FONTE_MONO);
        texto.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        texto.setText("\n  Selecione um relatório para visualizar.");
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(titulo, BorderLayout.WEST);
        topo.add(Componentes.linhaBotoes(
                new Botao("Copiar", Tema.TEXTO_SUAVE, true).aoClicar(e -> copiar()),
                new Botao("Exportar .txt", Tema.SECUNDARIA).aoClicar(e -> exportar())), BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);
        add(Componentes.rolagem(texto), BorderLayout.CENTER);
    }

    public void exibir(Relatorio relatorio) {
        atual = relatorio;
        titulo.setText(relatorio.getTitulo());
        texto.setText(relatorio.gerar());
        texto.setCaretPosition(0);
    }

    private void copiar() {
        if (atual == null) {
            Componentes.mostrarErro(this, "Gere um relatório primeiro.");
            return;
        }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(texto.getText()), null);
        Componentes.mostrarSucesso(this, "Relatório copiado para a área de transferência.");
    }

    private void exportar() {
        if (atual == null) {
            Componentes.mostrarErro(this, "Gere um relatório primeiro.");
            return;
        }
        String nome = Normalizer.normalize(atual.getTitulo(), Normalizer.Form.NFD)
                .replaceAll("[^\\p{ASCII}]", "").replaceAll("[^A-Za-z0-9]+", "_").toLowerCase();
        JFileChooser escolha = new JFileChooser();
        escolha.setSelectedFile(new File(nome + ".txt"));
        if (escolha.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Path destino = sistema.relatorios().exportar(atual, escolha.getSelectedFile().toPath());
                Componentes.mostrarSucesso(this, "Relatório salvo em:\n" + destino.toAbsolutePath());
            } catch (IOException e) {
                Componentes.mostrarErro(this, "Não foi possível salvar o arquivo: " + e.getMessage());
            }
        }
    }
}
