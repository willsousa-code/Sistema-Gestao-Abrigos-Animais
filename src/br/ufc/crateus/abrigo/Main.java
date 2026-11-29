package br.ufc.crateus.abrigo;

import br.ufc.crateus.abrigo.repository.BancoDeDados;
import br.ufc.crateus.abrigo.repository.DadosIniciais;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.view.JanelaPrincipal;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.SwingUtilities;


 
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        DadosIniciais.carregar(BancoDeDados.getInstancia());
        Sistema sistema = Sistema.getInstancia();
        SwingUtilities.invokeLater(() -> {
            Tema.aplicar();
            new JanelaPrincipal(sistema).setVisible(true);
        });
    }
}
