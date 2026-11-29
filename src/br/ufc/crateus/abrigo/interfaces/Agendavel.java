package br.ufc.crateus.abrigo.interfaces;

import java.time.LocalDateTime;


public interface Agendavel {

    LocalDateTime getDataHora();

    default boolean isFuturo() {
        return getDataHora() != null && getDataHora().isAfter(LocalDateTime.now());
    }

    
    default boolean aconteceNosProximosDias(int dias) {
        LocalDateTime agora = LocalDateTime.now();
        return getDataHora() != null
                && getDataHora().isAfter(agora)
                && !getDataHora().isAfter(agora.plusDays(dias));
    }
}
