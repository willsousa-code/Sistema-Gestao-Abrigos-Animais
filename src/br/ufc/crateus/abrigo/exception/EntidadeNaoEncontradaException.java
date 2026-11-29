package br.ufc.crateus.abrigo.exception;


public class EntidadeNaoEncontradaException extends AbrigoException {

    private static final long serialVersionUID = 1L;

    public EntidadeNaoEncontradaException(String tipo, int id) {
        super(tipo + " com ID " + id + " não foi encontrado(a).");
    }

    @Override
    public String getTitulo() {
        return "Registro não encontrado";
    }
}
