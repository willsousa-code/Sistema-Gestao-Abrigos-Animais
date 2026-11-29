package br.ufc.crateus.abrigo.view.componentes;

import br.ufc.crateus.abrigo.exception.AbrigoException;

/**
 * Operação disparada pela interface que pode violar uma regra de negócio.
 * Usada com expressões lambda para padronizar o tratamento de exceções nas telas.
 */
@FunctionalInterface
public interface AcaoSistema {

    void executar() throws AbrigoException;
}
