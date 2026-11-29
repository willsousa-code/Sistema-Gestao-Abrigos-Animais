package br.ufc.crateus.abrigo.exception;


public class AnimalIndisponivelException extends AbrigoException {

    private static final long serialVersionUID = 1L;

    public AnimalIndisponivelException(String nomeAnimal, String situacao) {
        super("O animal \"" + nomeAnimal + "\" não está disponível para adoção (situação: " + situacao + ").");
    }

    @Override
    public String getTitulo() {
        return "Animal indisponível";
    }
}
