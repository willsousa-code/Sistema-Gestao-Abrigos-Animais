package br.ufc.crateus.abrigo.model.atividade;

import java.time.LocalDateTime;

/** Evento beneficente para arrecadação de recursos. */
public class EventoBeneficente extends Atividade {

    private double metaArrecadacao;
    private double valorArrecadado;

    public EventoBeneficente(String titulo, String descricao, LocalDateTime dataHora, String local,
                             int vagas, double metaArrecadacao) {
        super(titulo, descricao, dataHora, local, vagas);
        this.metaArrecadacao = metaArrecadacao;
    }

    @Override
    public TipoAtividade getTipo() {
        return TipoAtividade.EVENTO_BENEFICENTE;
    }

    @Override
    public String getDetalhesEspecificos() {
        return String.format("Meta: R$ %.2f | Arrecadado: R$ %.2f (%.0f%%)", metaArrecadacao, valorArrecadado,
                metaArrecadacao == 0 ? 0 : valorArrecadado * 100 / metaArrecadacao);
    }

    public void registrarArrecadacao(double valor) {
        this.valorArrecadado += valor;
    }

    public double getMetaArrecadacao() {
        return metaArrecadacao;
    }

    public void setMetaArrecadacao(double metaArrecadacao) {
        this.metaArrecadacao = metaArrecadacao;
    }

    public double getValorArrecadado() {
        return valorArrecadado;
    }
}
