package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.InfoAbrigo;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.Constantes;

import javax.swing.JOptionPane;
import java.awt.Component;


public final class TelaSobre {

    private TelaSobre() {
    }

    public static void exibir(Component pai, Sistema sistema) {
        InfoAbrigo info = sistema.abrigo().obterInformacoes();
        String html = "<html><div style='width:430px'>"
                + "<h2 style='color:#B85E1C'>" + Constantes.NOME_CURTO + "</h2>"
                + "<b>" + Constantes.NOME_SISTEMA + "</b> - versão " + Constantes.VERSAO + "<br><br>"
                + "Plataforma para ONGs e abrigos organizarem animais resgatados, adoções, saúde veterinária, "
                + "voluntários, eventos e campanhas.<br><br>"
                + "<b>Perfis:</b> Voluntário, Veterinário e Administrador do abrigo.<br>"
                + "<b>Destaques:</b> controle de permissões, regras de negócio com exceções personalizadas, "
                + "notificações automáticas, relatórios, estatísticas e sistema inteligente de compatibilidade.<br><br>"
                + "<b>Abrigo:</b> " + info.getNome() + "<br>"
                + info.getEndereco() + " - " + info.getCidade() + "<br>"
                + info.getTelefone() + " | " + info.getEmail() + "<br>"
                + "Funcionamento: " + info.getHorarioFuncionamento() + "<br><br>"
                + "<i>" + Constantes.INSTITUICAO + "</i></div></html>";
        JOptionPane.showMessageDialog(pai, html, "Sobre o Sistema", JOptionPane.INFORMATION_MESSAGE);
    }
}
