package br.ufc.crateus.abrigo.exception;

public class RegistroProtegidoException extends AbrigoException {

    private static final long serialVersionUID = 1L;

    public RegistroProtegidoException(String mensagem) {
        super(mensagem);
    }

    @Override
    public String getTitulo() {
        return "Registro protegido";
    }
}
