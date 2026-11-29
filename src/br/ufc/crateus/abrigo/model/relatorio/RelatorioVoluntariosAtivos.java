package br.ufc.crateus.abrigo.model.relatorio;

import br.ufc.crateus.abrigo.model.atividade.Inscricao;
import br.ufc.crateus.abrigo.model.atividade.StatusInscricao;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;

import java.util.ArrayList;
import java.util.List;

/** Voluntários com conta ativa e o seu engajamento nas ações da ONG. */
public class RelatorioVoluntariosAtivos extends Relatorio {

    private final List<Voluntario> voluntarios;
    private final List<Inscricao> inscricoes;

    public RelatorioVoluntariosAtivos(List<Voluntario> voluntarios, List<Inscricao> inscricoes, String responsavel) {
        super("Voluntários Ativos", responsavel);
        this.voluntarios = new ArrayList<>(voluntarios);
        this.inscricoes = new ArrayList<>(inscricoes);
    }

    @Override
    protected void montarConteudo(StringBuilder sb) {
        long ativos = voluntarios.stream().filter(Voluntario::isAtivo).count();
        secao(sb, "Resumo");
        indicador(sb, "Voluntários cadastrados", voluntarios.size());
        indicador(sb, "Voluntários ativos", ativos);
        indicador(sb, "Inscrições em eventos/atividades", inscricoes.size());
        indicador(sb, "Participações confirmadas",
                inscricoes.stream().filter(i -> i.getStatus() == StatusInscricao.PARTICIPOU).count());

        secao(sb, "Engajamento por voluntário");
        sb.append(String.format("  %-4s %-24s %-26s %-10s %s%n", "ID", "Nome", "E-mail", "Inscrições", "Participou"));
        for (Voluntario v : voluntarios) {
            if (!v.isAtivo()) {
                continue;
            }
            long total = inscricoes.stream().filter(i -> i.getVoluntario().equals(v)).count();
            long participou = inscricoes.stream()
                    .filter(i -> i.getVoluntario().equals(v) && i.getStatus() == StatusInscricao.PARTICIPOU).count();
            sb.append(String.format("  %-4d %-24s %-26s %-10d %d%n", v.getId(), limitar(v.getNome(), 24),
                    limitar(v.getEmail(), 26), total, participou));
        }
    }
}
