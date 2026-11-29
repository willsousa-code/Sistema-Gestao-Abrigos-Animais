package br.ufc.crateus.abrigo.view.componentes;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Modelo de tabela genérico e reutilizável: recebe os nomes das colunas e uma
 * função que transforma cada objeto em uma linha. Evita escrever um TableModel por tela.
 *
 * @param <T> tipo dos objetos exibidos
 */
public class ModeloTabela<T> extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private final String[] colunas;
    private final transient Function<T, Object[]> extrator;
    private final transient List<T> itens = new ArrayList<>();

    public ModeloTabela(String[] colunas, Function<T, Object[]> extrator) {
        this.colunas = colunas.clone();
        this.extrator = extrator;
    }

    public void setItens(List<? extends T> novos) {
        itens.clear();
        itens.addAll(novos);
        fireTableDataChanged();
    }

    public T getItem(int linha) {
        return linha < 0 || linha >= itens.size() ? null : itens.get(linha);
    }

    public List<T> getItens() {
        return new ArrayList<>(itens);
    }

    @Override
    public int getRowCount() {
        return itens.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.length;
    }

    @Override
    public String getColumnName(int coluna) {
        return colunas[coluna];
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        Object valor = extrator.apply(itens.get(linha))[coluna];
        return valor == null ? "-" : valor;
    }

    @Override
    public boolean isCellEditable(int linha, int coluna) {
        return false;
    }
}
