package br.ufc.crateus.abrigo.util;

import java.util.HashMap;
import java.util.Map;


public final class GeradorId {

    private static final Map<Class<?>, Integer> CONTADORES = new HashMap<>();

    private GeradorId() {
    }

    
    public static synchronized int proximo(Class<?> tipo) {
        int proximo = CONTADORES.getOrDefault(tipo, 0) + 1;
        CONTADORES.put(tipo, proximo);
        return proximo;
    }

    
    public static synchronized void reiniciar() {
        CONTADORES.clear();
    }
}
