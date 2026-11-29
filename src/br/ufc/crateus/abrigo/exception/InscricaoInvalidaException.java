package br.ufc.crateus.abrigo.exception;


public class InscricaoInvalidaException extends AbrigoException {

    private static final long serialVersionUID = 1L;

    public InscricaoInvalidaException(String mensagem) {
        super(mensagem);
    }

    @Override
    public String getTitulo() {
        return "Inscrição não realizada";
    }
}
