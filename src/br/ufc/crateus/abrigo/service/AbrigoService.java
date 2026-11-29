package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.exception.DadosObrigatoriosException;
import br.ufc.crateus.abrigo.model.InfoAbrigo;
import br.ufc.crateus.abrigo.model.animal.StatusAdocao;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.repository.BancoDeDados;
import br.ufc.crateus.abrigo.util.Validador;


public class AbrigoService {

    private final BancoDeDados db;

    public AbrigoService(BancoDeDados db) {
        this.db = db;
    }

    public InfoAbrigo obterInformacoes() {
        return db.getInfoAbrigo();
    }

    public void atualizar(Usuario executor, String nome, String endereco, String cidade, String telefone,
                          String email, String horario, String capacidade) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_ABRIGO);
        Validador.obrigatorios("Nome do abrigo", nome, "Endereço", endereco, "Cidade", cidade,
                "Telefone", telefone, "Horário de funcionamento", horario);
        String emailValido = Validador.email(email);
        int capacidadeMaxima = Validador.inteiroNaoNegativo(capacidade, "Capacidade máxima");
        if (capacidadeMaxima < ocupacaoAtual()) {
            throw new DadosObrigatoriosException("Capacidade máxima (há " + ocupacaoAtual() + " animais no abrigo)");
        }
        InfoAbrigo info = db.getInfoAbrigo();
        info.setNome(nome.trim());
        info.setEndereco(endereco.trim());
        info.setCidade(cidade.trim());
        info.setTelefone(telefone.trim());
        info.setEmail(emailValido);
        info.setHorarioFuncionamento(horario.trim());
        info.setCapacidadeMaxima(capacidadeMaxima);
    }

    
    public int ocupacaoAtual() {
        return db.getAnimais().filtrar(a -> a.getStatusAdocao() != StatusAdocao.ADOTADO).size();
    }
}
