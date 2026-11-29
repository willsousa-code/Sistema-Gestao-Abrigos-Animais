package br.ufc.crateus.abrigo.view.componentes;

import br.ufc.crateus.abrigo.exception.AbrigoException;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.function.Consumer;

/**
 * Fábrica de componentes padronizados e métodos estáticos de mensagens.
 * Centraliza o visual (fontes, cores, bordas) e o tratamento de erros das telas.
 */
public final class Componentes {

    private Componentes() {
    }

    // ---------------------------------------------------------------- textos

    public static JLabel titulo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Tema.FONTE_TITULO);
        rotulo.setForeground(Tema.TEXTO);
        return rotulo;
    }

    public static JLabel subtitulo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Tema.FONTE_SUBTITULO);
        rotulo.setForeground(Tema.TEXTO);
        return rotulo;
    }

    public static JLabel texto(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Tema.FONTE_NORMAL);
        rotulo.setForeground(Tema.TEXTO);
        return rotulo;
    }

    public static JLabel textoSuave(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Tema.FONTE_PEQUENA);
        rotulo.setForeground(Tema.TEXTO_SUAVE);
        return rotulo;
    }

    // ---------------------------------------------------------------- campos

    public static JTextField campo(int colunas) {
        JTextField campo = new JTextField(colunas);
        estilizarCampo(campo);
        return campo;
    }

    public static JTextField campo(String valorInicial) {
        JTextField campo = campo(18);
        campo.setText(valorInicial);
        return campo;
    }

    public static JPasswordField campoSenha() {
        JPasswordField campo = new JPasswordField(18);
        estilizarCampo(campo);
        return campo;
    }

    public static JTextArea areaTexto(int linhas, int colunas) {
        JTextArea area = new JTextArea(linhas, colunas);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(Tema.FONTE_NORMAL);
        area.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        return area;
    }

    private static void estilizarCampo(JTextField campo) {
        campo.setFont(Tema.FONTE_NORMAL);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA), BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    /** Combo com os valores informados; se {@code opcaoTodos} não for nula, ela aparece primeiro (valor nulo). */
    @SafeVarargs
    public static <T> JComboBox<Object> combo(String opcaoTodos, T... valores) {
        JComboBox<Object> combo = new JComboBox<>();
        if (opcaoTodos != null) {
            combo.addItem(opcaoTodos);
        }
        for (T valor : valores) {
            combo.addItem(valor);
        }
        combo.setFont(Tema.FONTE_NORMAL);
        combo.setBackground(Tema.SUPERFICIE);
        return combo;
    }

    /** Valor selecionado no combo, ou {@code null} se a opção "todos" estiver marcada. */
    @SuppressWarnings("unchecked")
    public static <T> T selecionado(JComboBox<Object> combo, Class<T> tipo) {
        Object valor = combo.getSelectedItem();
        return tipo.isInstance(valor) ? (T) valor : null;
    }

    // ---------------------------------------------------------------- contêineres

    /** Painel branco com borda suave, usado como "cartão". */
    public static JPanel cartao(java.awt.LayoutManager layout) {
        JPanel painel = new JPanel(layout);
        painel.setBackground(Tema.SUPERFICIE);
        painel.setBorder(bordaCartao(16));
        return painel;
    }

    public static Border bordaCartao(int espaco) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.BORDA),
                BorderFactory.createEmptyBorder(espaco, espaco, espaco, espaco));
    }

    public static JPanel linhaBotoes(Component... componentes) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        painel.setOpaque(false);
        for (Component componente : componentes) {
            painel.add(componente);
        }
        return painel;
    }

    /** Cabeçalho de página com título e descrição. */
    public static JPanel cabecalho(String titulo, String descricao) {
        JPanel painel = new JPanel(new BorderLayout(0, 4));
        painel.setOpaque(false);
        painel.add(titulo(titulo), BorderLayout.NORTH);
        if (descricao != null) {
            painel.add(textoSuave(descricao), BorderLayout.CENTER);
        }
        painel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        return painel;
    }

    public static JScrollPane rolagem(JComponent componente) {
        JScrollPane rolagem = new JScrollPane(componente);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.BORDA));
        rolagem.getViewport().setBackground(Tema.SUPERFICIE);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);
        return rolagem;
    }

    // ---------------------------------------------------------------- tabelas

    public static JTable tabela(TableModel modelo) {
        JTable tabela = new JTable(modelo);
        tabela.setRowHeight(30);
        tabela.setFont(Tema.FONTE_NORMAL);
        tabela.setShowVerticalLines(false);
        tabela.setGridColor(Tema.BORDA);
        tabela.setFillsViewportHeight(true);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setAutoCreateRowSorter(true);
        tabela.setIntercellSpacing(new Dimension(0, 1));
        JTableHeader cabecalho = tabela.getTableHeader();
        cabecalho.setFont(Tema.FONTE_NEGRITO);
        cabecalho.setBackground(Tema.PRIMARIA_CLARA);
        cabecalho.setForeground(Tema.TEXTO);
        cabecalho.setPreferredSize(new Dimension(cabecalho.getPreferredSize().width, 34));
        cabecalho.setReorderingAllowed(false);
        tabela.setDefaultRenderer(Object.class, new RenderizadorStatus());
        tabela.setDefaultRenderer(Integer.class, new RenderizadorStatus());
        return tabela;
    }

    /** Índice no modelo da linha selecionada (considera ordenação) ou -1. */
    public static int linhaSelecionada(JTable tabela) {
        int linha = tabela.getSelectedRow();
        return linha < 0 ? -1 : tabela.convertRowIndexToModel(linha);
    }

    /** Executa a ação ao dar duplo clique em uma linha. */
    public static void duploClique(JTable tabela, Runnable acao) {
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tabela.getSelectedRow() >= 0) {
                    acao.run();
                }
            }
        });
    }

    /** Renderizador com linhas zebradas e cores conforme o status exibido. */
    private static class RenderizadorStatus extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionado,
                                                       boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(tabela, valor, selecionado, false, linha, coluna);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setHorizontalAlignment(valor instanceof Number ? SwingConstants.CENTER : SwingConstants.LEFT);
            if (!selecionado) {
                setBackground(linha % 2 == 0 ? Tema.SUPERFICIE : Tema.ZEBRA);
            }
            setForeground(corDoTexto(String.valueOf(valor)));
            String dica = String.valueOf(valor);
            setToolTipText(dica.length() > 18 ? dica : null);
            setFont(getForeground().equals(Tema.TEXTO) ? Tema.FONTE_NORMAL : Tema.FONTE_NEGRITO);
            return this;
        }
    }

    /** Cor semântica para palavras de status (verde = positivo, laranja = atenção, vermelho = problema). */
    public static Color corDoTexto(String texto) {
        String t = texto.toLowerCase().trim();
        if (t.split("\\s+").length > 3) {
            return Tema.TEXTO; // textos livres (descrições) não recebem cor de status
        }
        if (t.startsWith("baixa") || t.contains("crítico") || t.contains("rejeitad") || t.contains("cancelad") || t.contains("vencid")
                || t.contains("faltou") || t.contains("indisponível") || t.contains("devolvido")) {
            return Tema.ERRO;
        }
        if (t.equals("disponível") || t.contains("aprovad") || t.equals("saudável") || t.contains("participou")
                || t.equals("realizada") || t.equals("ativa") || t.equals("ativo") || t.contains("inscrições abertas")
                || t.equals("confirmada") || t.startsWith("alta")) {
            return Tema.SUCESSO;
        }
        if (t.contains("pendente") || t.contains("em processo") || t.contains("em tratamento")
                || t.contains("agendada") || t.contains("observação") || t.startsWith("média")
                || t.contains("encerradas")) {
            return Tema.ALERTA;
        }
        if (t.equals("adotado") || t.equals("concluído")) {
            return Tema.INFO;
        }
        return Tema.TEXTO;
    }

    // ---------------------------------------------------------------- mensagens

    public static void mostrarSucesso(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void mostrarErro(Component pai, AbrigoException erro) {
        JOptionPane.showMessageDialog(pai, quebrarLinhas(erro.getMessage()), erro.getTitulo(), JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarErro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, quebrarLinhas(mensagem), "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static void mostrarInfo(Component pai, String titulo, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component pai, String mensagem) {
        return JOptionPane.showConfirmDialog(pai, quebrarLinhas(mensagem), "Confirmação",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Pede um texto ao usuário; devolve {@code null} se cancelar. */
    public static String perguntar(Component pai, String mensagem, String titulo) {
        return JOptionPane.showInputDialog(pai, mensagem, titulo, JOptionPane.QUESTION_MESSAGE);
    }

    /**
     * Executa uma ação do sistema exibindo sucesso ou o erro de regra de negócio.
     *
     * @return {@code true} se a ação foi concluída
     */
    public static boolean executar(Component pai, AcaoSistema acao, String mensagemSucesso) {
        try {
            acao.executar();
            if (mensagemSucesso != null) {
                mostrarSucesso(pai, mensagemSucesso);
            }
            return true;
        } catch (AbrigoException e) {
            mostrarErro(pai, e);
            return false;
        }
    }

    /** Versão que entrega o resultado da ação a um consumidor. */
    public static <T> void executarComResultado(Component pai, Fornecedor<T> acao, Consumer<T> aoConcluir) {
        try {
            aoConcluir.accept(acao.obter());
        } catch (AbrigoException e) {
            mostrarErro(pai, e);
        }
    }

    /** Fornecedor de valor que pode lançar exceção de regra de negócio. */
    @FunctionalInterface
    public interface Fornecedor<T> {
        T obter() throws AbrigoException;
    }

    private static String quebrarLinhas(String texto) {
        if (texto == null || texto.length() <= 70) {
            return texto;
        }
        StringBuilder sb = new StringBuilder();
        int coluna = 0;
        for (String palavra : texto.split(" ")) {
            if (coluna + palavra.length() > 70) {
                sb.append('\n');
                coluna = 0;
            }
            sb.append(palavra).append(' ');
            coluna += palavra.length() + 1;
        }
        return sb.toString().trim();
    }
}
