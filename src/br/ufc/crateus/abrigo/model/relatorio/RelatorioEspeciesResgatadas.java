package br.ufc.crateus.abrigo.model.relatorio;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.Especie;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Ranking das espécies e raças mais resgatadas. */
public class RelatorioEspeciesResgatadas extends Relatorio {

    private final List<Animal> animais;

    public RelatorioEspeciesResgatadas(List<Animal> animais, String responsavel) {
        super("Espécies Mais Resgatadas", responsavel);
        this.animais = new ArrayList<>(animais);
    }

    @Override
    protected void montarConteudo(StringBuilder sb) {
        Map<Especie, Integer> porEspecie = new EnumMap<>(Especie.class);
        Map<String, Integer> porRaca = new HashMap<>();
        for (Animal animal : animais) {
            porEspecie.merge(animal.getEspecie(), 1, Integer::sum);
            porRaca.merge(animal.getEspecie().getDescricao() + " - " + animal.getRaca(), 1, Integer::sum);
        }
        int total = Math.max(1, animais.size());
        int maximo = porEspecie.values().stream().max(Integer::compare).orElse(1);

        secao(sb, "Ranking por espécie");
        porEspecie.entrySet().stream()
                .sorted(Map.Entry.<Especie, Integer>comparingByValue().reversed())
                .forEach(e -> sb.append(String.format("  %-8s %4d  (%5.1f%%)  %s%n", e.getKey(), e.getValue(),
                        e.getValue() * 100.0 / total, barra(e.getValue(), maximo, 35))));

        secao(sb, "Raças mais frequentes");
        porRaca.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(8)
                .forEach(e -> sb.append(String.format("  %-34s %d%n", limitar(e.getKey(), 34), e.getValue())));
    }
}
