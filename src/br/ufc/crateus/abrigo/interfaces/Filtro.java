package br.ufc.crateus.abrigo.interfaces;

/**
 * Critério de seleção usado nas pesquisas dos repositórios.
 * É uma interface funcional: pode ser implementada com expressões lambda,
 * e os métodos default permitem combinar filtros (e / ou / negação).
 *
 * @param <T> tipo de objeto filtrado
 */
@FunctionalInterface
public interface Filtro<T> {

    boolean aceitar(T item);

    default Filtro<T> e(Filtro<T> outro) {
        return item -> this.aceitar(item) && outro.aceitar(item);
    }

    default Filtro<T> ou(Filtro<T> outro) {
        return item -> this.aceitar(item) || outro.aceitar(item);
    }

    default Filtro<T> negar() {
        return item -> !this.aceitar(item);
    }

    
    static <T> Filtro<T> todos() {
        return item -> true;
    }
}
