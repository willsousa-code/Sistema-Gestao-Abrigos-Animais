package br.ufc.crateus.abrigo.view.componentes;

import javax.swing.JComponent;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Font;
import java.util.Locale;

/**
 * Identidade visual do sistema: cores quentes (laranja/caramelo) remetendo ao
 * cuidado animal, com verde-água como cor de apoio. Todas as telas usam estas constantes.
 */
public final class Tema {

    private Tema() {
    }

    public static final Color PRIMARIA = new Color(0xE0, 0x7A, 0x2F);
    public static final Color PRIMARIA_ESCURA = new Color(0xB8, 0x5E, 0x1C);
    public static final Color PRIMARIA_CLARA = new Color(0xFC, 0xE8, 0xD5);
    public static final Color SECUNDARIA = new Color(0x2A, 0x9D, 0x8F);
    public static final Color FUNDO = new Color(0xFB, 0xF6, 0xF0);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color BORDA = new Color(0xEA, 0xDF, 0xD3);
    public static final Color TEXTO = new Color(0x2D, 0x2A, 0x26);
    public static final Color TEXTO_SUAVE = new Color(0x7A, 0x71, 0x6A);
    public static final Color BARRA_LATERAL = new Color(0x3D, 0x2C, 0x23);
    public static final Color BARRA_LATERAL_ITEM = new Color(0x55, 0x40, 0x33);
    public static final Color SUCESSO = new Color(0x2E, 0x9E, 0x5B);
    public static final Color ERRO = new Color(0xD6, 0x45, 0x45);
    public static final Color ALERTA = new Color(0xD9, 0x8E, 0x1F);
    public static final Color INFO = new Color(0x3B, 0x82, 0xC4);
    public static final Color ZEBRA = new Color(0xFD, 0xFA, 0xF6);
    public static final Color SELECAO = new Color(0xFB, 0xD9, 0xB8);

    private static final String FAMILIA = Font.SANS_SERIF;
    public static final Font FONTE_TITULO_GRANDE = new Font(FAMILIA, Font.BOLD, 30);
    public static final Font FONTE_TITULO = new Font(FAMILIA, Font.BOLD, 22);
    public static final Font FONTE_SUBTITULO = new Font(FAMILIA, Font.BOLD, 16);
    public static final Font FONTE_NORMAL = new Font(FAMILIA, Font.PLAIN, 14);
    public static final Font FONTE_NEGRITO = new Font(FAMILIA, Font.BOLD, 14);
    public static final Font FONTE_PEQUENA = new Font(FAMILIA, Font.PLAIN, 12);
    public static final Font FONTE_MONO = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    /** Ajusta os padrões do Swing para combinar com a identidade visual. */
    public static void aplicar() {
        Locale.setDefault(Locale.of("pt", "BR"));
        JComponent.setDefaultLocale(Locale.of("pt", "BR"));
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignorada) {
            // mantém o look and feel padrão
        }
        FontUIResource fonte = new FontUIResource(FONTE_NORMAL);
        for (String chave : new String[]{"Label.font", "Button.font", "TextField.font", "PasswordField.font",
                "ComboBox.font", "CheckBox.font", "RadioButton.font", "TextArea.font", "Table.font",
                "TableHeader.font", "List.font", "TabbedPane.font", "OptionPane.messageFont",
                "OptionPane.buttonFont", "ToggleButton.font", "Spinner.font", "ToolTip.font"}) {
            UIManager.put(chave, fonte);
        }
        ColorUIResource fundo = new ColorUIResource(FUNDO);
        UIManager.put("Panel.background", fundo);
        UIManager.put("OptionPane.background", fundo);
        UIManager.put("CheckBox.background", fundo);
        UIManager.put("RadioButton.background", fundo);
        UIManager.put("TabbedPane.selected", new ColorUIResource(SUPERFICIE));
        UIManager.put("TabbedPane.contentAreaColor", new ColorUIResource(FUNDO));
        UIManager.put("Table.selectionBackground", new ColorUIResource(SELECAO));
        UIManager.put("Table.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("List.selectionBackground", new ColorUIResource(SELECAO));
        UIManager.put("List.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("Button.select", new ColorUIResource(PRIMARIA_CLARA));
        UIManager.put("ToggleButton.select", new ColorUIResource(PRIMARIA_CLARA));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(SELECAO));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("OptionPane.okButtonText", "OK");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        UIManager.put("OptionPane.yesButtonText", "Sim");
        UIManager.put("OptionPane.noButtonText", "Não");
        UIManager.put("FileChooser.saveButtonText", "Salvar");
        UIManager.put("FileChooser.cancelButtonText", "Cancelar");
    }
}
