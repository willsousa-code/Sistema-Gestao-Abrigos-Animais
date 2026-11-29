package br.ufc.crateus.abrigo.model.saude;

import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.usuario.Veterinario;
import br.ufc.crateus.abrigo.util.DataUtil;

import java.time.LocalDate;

/** Aplicação de vacina, com controle da data da próxima dose. */
public class Vacina extends RegistroMedico {

    private final String nome;
    private String lote;
    private String fabricante;
    private LocalDate dataProximaDose;
    /** Evita repetir o alerta de vencimento para a mesma aplicação. */
    private boolean alertaEmitido;

    public Vacina(Animal animal, Veterinario veterinario, String nome, LocalDate dataAplicacao,
                  LocalDate dataProximaDose, String lote, String fabricante, String observacoes) {
        super(animal, veterinario, dataAplicacao, observacoes);
        this.nome = nome;
        this.dataProximaDose = dataProximaDose;
        this.lote = lote;
        this.fabricante = fabricante;
    }

    @Override
    public String getTipoRegistro() {
        return "Vacina";
    }

    @Override
    public String getResumo() {
        String resumo = nome + (lote == null || lote.isBlank() ? "" : " (lote " + lote + ")");
        if (dataProximaDose != null) {
            resumo += " - próxima dose: " + DataUtil.formatar(dataProximaDose);
        }
        return resumo;
    }

    /** A dose de reforço vence dentro do prazo informado (e ainda não venceu). */
    public boolean isProximaDoVencimento(int dias) {
        if (dataProximaDose == null) {
            return false;
        }
        long restante = DataUtil.diasAte(dataProximaDose);
        return restante >= 0 && restante <= dias;
    }

    public boolean isVencida() {
        return dataProximaDose != null && dataProximaDose.isBefore(LocalDate.now());
    }

    public String getNome() {
        return nome;
    }

    public LocalDate getDataAplicacao() {
        return getData();
    }

    public String getLote() {
        return lote;
    }

    public void setLote(String lote) {
        this.lote = lote;
    }

    public String getFabricante() {
        return fabricante;
    }

    public void setFabricante(String fabricante) {
        this.fabricante = fabricante;
    }

    public LocalDate getDataProximaDose() {
        return dataProximaDose;
    }

    public void setDataProximaDose(LocalDate dataProximaDose) {
        this.dataProximaDose = dataProximaDose;
        this.alertaEmitido = false;
    }

    public boolean isAlertaEmitido() {
        return alertaEmitido;
    }

    public void marcarAlertaEmitido() {
        this.alertaEmitido = true;
    }
}
