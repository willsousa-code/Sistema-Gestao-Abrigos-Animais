package br.ufc.crateus.abrigo.model.saude;

import br.ufc.crateus.abrigo.interfaces.Agendavel;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.usuario.Veterinario;
import br.ufc.crateus.abrigo.util.DataUtil;

import java.time.LocalDateTime;

/** Consulta veterinária, que pode ser agendada para o futuro ou registrada como realizada. */
public class Consulta extends RegistroMedico implements Agendavel {

    private LocalDateTime dataHora;
    private String motivo;
    private String diagnostico;
    private double pesoKg;
    private StatusConsulta status;

    public Consulta(Animal animal, Veterinario veterinario, LocalDateTime dataHora,
                    String motivo, String diagnostico, double pesoKg, String observacoes) {
        super(animal, veterinario, dataHora.toLocalDate(), observacoes);
        this.dataHora = dataHora;
        this.motivo = motivo;
        this.diagnostico = diagnostico;
        this.pesoKg = pesoKg;
        this.status = dataHora.isAfter(LocalDateTime.now()) ? StatusConsulta.AGENDADA : StatusConsulta.REALIZADA;
    }

    @Override
    public String getTipoRegistro() {
        return "Consulta";
    }

    @Override
    public String getResumo() {
        StringBuilder sb = new StringBuilder(motivo);
        if (status == StatusConsulta.AGENDADA) {
            sb.append(" [agendada para ").append(DataUtil.formatar(dataHora)).append("]");
        } else if (status == StatusConsulta.CANCELADA) {
            sb.append(" [cancelada]");
        } else if (diagnostico != null && !diagnostico.isBlank()) {
            sb.append(" - Diagnóstico: ").append(diagnostico);
        }
        if (pesoKg > 0) {
            sb.append(String.format(" (%.1f kg)", pesoKg));
        }
        return sb.toString();
    }

    /** Conclui uma consulta agendada, registrando diagnóstico e peso. */
    public void concluir(String diagnostico, double pesoKg) {
        this.diagnostico = diagnostico;
        if (pesoKg > 0) {
            this.pesoKg = pesoKg;
        }
        this.status = StatusConsulta.REALIZADA;
    }

    public void cancelar() {
        this.status = StatusConsulta.CANCELADA;
    }

    @Override
    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getMotivo() {
        return motivo;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public StatusConsulta getStatus() {
        return status;
    }
}
