package br.ufc.crateus.abrigo.model.relatorio;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.EstadoSaude;
import br.ufc.crateus.abrigo.model.saude.Tratamento;
import br.ufc.crateus.abrigo.util.DataUtil;

import java.util.ArrayList;
import java.util.List;

/** Animais em tratamento (comum ou crítico) e os tratamentos em andamento. */
public class RelatorioAnimaisEmTratamento extends Relatorio {

    private final List<Animal> animais;
    private final List<Tratamento> tratamentosAtivos;

    public RelatorioAnimaisEmTratamento(List<Animal> animaisEmTratamento, List<Tratamento> tratamentosAtivos,
                                        String responsavel) {
        super("Animais em Tratamento", responsavel);
        this.animais = new ArrayList<>(animaisEmTratamento);
        this.tratamentosAtivos = new ArrayList<>(tratamentosAtivos);
    }

    @Override
    protected void montarConteudo(StringBuilder sb) {
        long criticos = animais.stream().filter(a -> a.getEstadoSaude() == EstadoSaude.CRITICO).count();
        secao(sb, "Resumo");
        indicador(sb, "Animais em tratamento", animais.size());
        indicador(sb, "Em estado crítico (bloqueados p/ adoção)", criticos);
        indicador(sb, "Tratamentos em andamento", tratamentosAtivos.size());

        secao(sb, "Animais");
        if (animais.isEmpty()) {
            sb.append("  Nenhum animal em tratamento no momento.\n");
            return;
        }
        for (Animal animal : animais) {
            sb.append(String.format("  #%-3d %-12s %-6s %-20s Status: %s%n", animal.getId(),
                    limitar(animal.getNome(), 12), animal.getEspecie(), animal.getEstadoSaude(), animal.getStatusAdocao()));
            sb.append("       Situação: ").append(animal.getDescricaoSaude()).append('\n');
            for (Tratamento t : tratamentosAtivos) {
                if (t.getAnimal().equals(animal)) {
                    sb.append(String.format("       • %s%s (desde %s, vet. %s)%n", t.isCritico() ? "[CRÍTICO] " : "",
                            t.getDescricao(), DataUtil.formatar(t.getDataInicio()), t.getVeterinario().getNome()));
                }
            }
        }
    }
}
