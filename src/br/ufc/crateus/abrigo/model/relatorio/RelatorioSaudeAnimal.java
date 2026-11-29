package br.ufc.crateus.abrigo.model.relatorio;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.saude.Cirurgia;
import br.ufc.crateus.abrigo.model.saude.Consulta;
import br.ufc.crateus.abrigo.model.saude.HistoricoMedico;
import br.ufc.crateus.abrigo.model.saude.Medicamento;
import br.ufc.crateus.abrigo.model.saude.RegistroMedico;
import br.ufc.crateus.abrigo.model.saude.Tratamento;
import br.ufc.crateus.abrigo.model.saude.Vacina;
import br.ufc.crateus.abrigo.util.DataUtil;

/** Relatório médico individual de um animal, emitido pelo veterinário. */
public class RelatorioSaudeAnimal extends Relatorio {

    private final HistoricoMedico historico;

    public RelatorioSaudeAnimal(HistoricoMedico historico, String responsavel) {
        super("Relatório Médico - " + historico.getAnimal().getNome(), responsavel);
        this.historico = historico;
    }

    @Override
    protected void montarConteudo(StringBuilder sb) {
        Animal a = historico.getAnimal();
        secao(sb, "Identificação");
        indicador(sb, "Animal", a.getNome() + " (#" + a.getId() + ")");
        indicador(sb, "Espécie / raça", a.getEspecie() + " / " + a.getRaca());
        indicador(sb, "Idade / porte", a.getIdadeFormatada() + " / " + a.getPorte());
        indicador(sb, "Data do resgate", DataUtil.formatar(a.getDataResgate()));
        indicador(sb, "Estado de saúde", a.getEstadoSaude());
        indicador(sb, "Situação clínica", a.getDescricaoSaude());
        indicador(sb, "Status de adoção", a.getStatusAdocao());

        secao(sb, "Resumo do prontuário");
        indicador(sb, "Consultas", historico.getRegistros(Consulta.class).size());
        indicador(sb, "Vacinas aplicadas", historico.getRegistros(Vacina.class).size());
        indicador(sb, "Medicamentos prescritos", historico.getRegistros(Medicamento.class).size());
        indicador(sb, "Tratamentos", historico.getRegistros(Tratamento.class).size());
        indicador(sb, "Cirurgias", historico.getRegistros(Cirurgia.class).size());

        secao(sb, "Vacinas e próximas doses");
        if (historico.getRegistros(Vacina.class).isEmpty()) {
            sb.append("  Nenhuma vacina registrada.\n");
        }
        for (Vacina v : historico.getRegistros(Vacina.class)) {
            String situacao = v.getDataProximaDose() == null ? "dose única"
                    : v.isVencida() ? "REFORÇO VENCIDO"
                    : "reforço em " + DataUtil.formatar(v.getDataProximaDose());
            sb.append(String.format("  %s  %-26s %s%n", DataUtil.formatar(v.getDataAplicacao()),
                    limitar(v.getNome(), 26), situacao));
        }

        secao(sb, "Histórico médico completo");
        if (historico.isVazio()) {
            sb.append("  Nenhum registro médico.\n");
        }
        for (RegistroMedico registro : historico.getRegistros()) {
            sb.append("  ").append(registro.formatarLinha()).append('\n');
            if (registro.getObservacoes() != null && !registro.getObservacoes().isBlank()) {
                sb.append("      Obs.: ").append(registro.getObservacoes()).append('\n');
            }
        }
    }
}
