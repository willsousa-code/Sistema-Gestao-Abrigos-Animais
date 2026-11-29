
package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.interfaces.EstrategiaCompatibilidade;
import br.ufc.crateus.abrigo.model.adocao.Adocao;
import br.ufc.crateus.abrigo.model.adocao.Candidato;
import br.ufc.crateus.abrigo.model.adocao.ResultadoCompatibilidade;
import br.ufc.crateus.abrigo.model.adocao.TipoMoradia;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.Especie;
import br.ufc.crateus.abrigo.model.animal.Porte;
import br.ufc.crateus.abrigo.model.animal.Temperamento;

import java.util.ArrayList;
import java.util.List;

public class CompatibilidadePorPerfil implements EstrategiaCompatibilidade {

    @Override
    public String getNome() {
        return "Compatibilidade por perfil (moradia, histórico, preferências e perfil do animal)";
    }

    @Override
    public ResultadoCompatibilidade calcular(Candidato candidato, Animal animal, List<Adocao> historico) {
        List<String> motivos = new ArrayList<>();

        int total = pontuarMoradia(candidato, animal, motivos)
                + pontuarHistorico(historico, motivos)
                + pontuarPreferencias(candidato, animal, motivos)
                + pontuarPerfilAnimal(candidato, animal, motivos);

        return new ResultadoCompatibilidade(candidato, animal, total, motivos);
    }

    private int pontuarMoradia(Candidato c, Animal a, List<String> motivos) {
        int pontos;

        if (a.getEspecie() != Especie.CAO) {
            pontos = a.getPorte() == Porte.GRANDE
                    && c.getTipoMoradia() == TipoMoradia.APARTAMENTO ? 20 : 28;
        } else {
            pontos = switch (c.getTipoMoradia()) {
                case APARTAMENTO -> switch (a.getPorte()) {
                    case PEQUENO -> 28;
                    case MEDIO -> 16;
                    case GRANDE -> 5;
                };
                case CASA_SEM_QUINTAL -> switch (a.getPorte()) {
                    case PEQUENO -> 28;
                    case MEDIO -> 24;
                    case GRANDE -> 12;
                };
                case CASA_COM_QUINTAL -> a.getPorte() == Porte.PEQUENO ? 27 : 30;
                case SITIO_CHACARA -> a.getPorte() == Porte.PEQUENO ? 22 : 30;
            };
        }

        motivos.add(String.format("Moradia (%s) x porte %s: %d/30",
                c.getTipoMoradia().getDescricao(),
                a.getPorte().getDescricao().toLowerCase(),
                pontos));

        return pontos;
    }

    private int pontuarHistorico(List<Adocao> historico, List<String> motivos) {
        long bemSucedidas = historico.stream()
                .filter(h -> !h.isDevolvida())
                .count();

        long devolucoes = historico.size() - bemSucedidas;

        int pontos = (int) Math.max(0, Math.min(25,
                12 + bemSucedidas * 7 - devolucoes * 10));

        String descricao = historico.isEmpty()
                ? "primeira adoção"
                : bemSucedidas + " adoção(ões) ativa(s), "
                + devolucoes + " devolução(ões)";

        motivos.add(String.format("Histórico (%s): %d/25", descricao, pontos));

        return pontos;
    }

    private int pontuarPreferencias(Candidato c, Animal a, List<String> motivos) {
        int especie;

        if (c.getEspeciePreferida() == null) {
            especie = 11;
        } else {
            especie = c.getEspeciePreferida() == a.getEspecie() ? 15 : 2;
        }

        int porte;

        if (c.getPortePreferido() == null) {
            porte = 7;
        } else if (c.getPortePreferido() == a.getPorte()) {
            porte = 10;
        } else {
            porte = Math.abs(c.getPortePreferido().ordinal()
                    - a.getPorte().ordinal()) == 1 ? 5 : 0;
        }

        motivos.add(String.format("Preferências (espécie %s, porte %s): %d/25",
                c.getEspeciePreferida() == null
                        ? "indiferente"
                        : c.getEspeciePreferida().getDescricao().toLowerCase(),
                c.getPortePreferido() == null
                        ? "indiferente"
                        : c.getPortePreferido().getDescricao().toLowerCase(),
                especie + porte));

        return especie + porte;
    }

    private int pontuarPerfilAnimal(Candidato c, Animal a, List<String> motivos) {
        int pontos = 10;
        List<String> detalhes = new ArrayList<>();

        if (a.getEstadoSaude().isEmTratamento()) {
            if (c.isAceitaAnimalEmTratamento()) {
                detalhes.add("aceita animal em tratamento");
            } else {
                pontos -= 6;
                detalhes.add("animal em tratamento");
            }
        }

        if (a.isIdoso() || a.getIdadeAnos() == 0) {
            if (c.isExperienciaComAnimais()) {
                pontos += 4;
                detalhes.add("experiência para "
                        + (a.isIdoso() ? "idoso" : "filhote"));
            } else {
                pontos -= 2;
            }
        } else if (c.isExperienciaComAnimais()) {
            pontos += 3;
            detalhes.add("tem experiência");
        }

        if (a.getTemperamento() == Temperamento.AGITADO
                && c.getTipoMoradia() == TipoMoradia.APARTAMENTO) {
            pontos -= 4;
            detalhes.add("agitado em apartamento");
        }

        if (a.getTemperamento() == Temperamento.BRINCALHAO
                && c.isTemCriancas()) {
            pontos += 4;
            detalhes.add("brincalhão com crianças");
        }

        if (a.getTemperamento() == Temperamento.TIMIDO
                && (c.isTemCriancas() || c.isPossuiOutrosAnimais())) {
            pontos -= 3;
            detalhes.add("tímido em casa movimentada");
        }

        if (a.getTemperamento() == Temperamento.CALMO) {
            pontos += 3;
        }

        pontos = Math.max(0, Math.min(20, pontos));

        motivos.add(String.format("Perfil do animal (%s): %d/20",
                detalhes.isEmpty()
                        ? a.getTemperamento().getDescricao().toLowerCase()
                        : String.join(", ", detalhes),
                pontos));

        return pontos;
    }
}
