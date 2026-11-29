package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.exception.AutenticacaoException;
import br.ufc.crateus.abrigo.exception.DadosObrigatoriosException;
import br.ufc.crateus.abrigo.exception.EntidadeNaoEncontradaException;
import br.ufc.crateus.abrigo.exception.PermissaoNegadaException;
import br.ufc.crateus.abrigo.exception.RegistroProtegidoException;
import br.ufc.crateus.abrigo.model.atividade.Atividade;
import br.ufc.crateus.abrigo.model.notificacao.TipoNotificacao;
import br.ufc.crateus.abrigo.model.usuario.Administrador;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.TipoUsuario;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Veterinario;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.repository.BancoDeDados;
import br.ufc.crateus.abrigo.repository.UsuarioRepository;
import br.ufc.crateus.abrigo.util.Validador;

import java.util.ArrayList;
import java.util.List;


public class UsuarioService {

    private final BancoDeDados db;
    private final UsuarioRepository usuarios;
    private final NotificacaoService notificacoes;

    public UsuarioService(BancoDeDados db, NotificacaoService notificacoes) {
        this.db = db;
        this.usuarios = db.getUsuarios();
        this.notificacoes = notificacoes;
    }

    

    public Voluntario cadastrarVoluntario(String nome, String email, String senha, String confirmacao,
                                          String telefone, String disponibilidade, String interesses)
            throws AbrigoException {
        String emailValido = validarDadosBasicos(nome, email, senha, confirmacao, telefone);
        Voluntario voluntario = new Voluntario(nome.trim(), emailValido, senha, telefone.trim(),
                disponibilidade, interesses);
        usuarios.salvar(voluntario);
        boasVindas(voluntario);
        return voluntario;
    }

    public Veterinario cadastrarVeterinario(String nome, String email, String senha, String confirmacao,
                                            String telefone, String crmv, String especialidade)
            throws AbrigoException {
        String emailValido = validarDadosBasicos(nome, email, senha, confirmacao, telefone);
        Validador.obrigatorio(crmv, "CRMV");
        Veterinario veterinario = new Veterinario(nome.trim(), emailValido, senha, telefone.trim(),
                crmv.trim(), especialidade);
        usuarios.salvar(veterinario);
        boasVindas(veterinario);
        return veterinario;
    }

    
    public Usuario cadastrarPeloAdministrador(Usuario executor, TipoUsuario tipo, String nome, String email,
                                              String senha, String telefone, String detalhe1, String detalhe2)
            throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_USUARIOS);
        Validador.obrigatorio(tipo, "Tipo de usuário");
        String emailValido = validarDadosBasicos(nome, email, senha, senha, telefone);
        Usuario novo = switch (tipo) {
            case VOLUNTARIO -> new Voluntario(nome.trim(), emailValido, senha, telefone.trim(), detalhe1, detalhe2);
            case VETERINARIO -> new Veterinario(nome.trim(), emailValido, senha, telefone.trim(),
                    Validador.obrigatorio(detalhe1, "CRMV"), detalhe2);
            case ADMINISTRADOR -> new Administrador(nome.trim(), emailValido, senha, telefone.trim(), detalhe1);
        };
        usuarios.salvar(novo);
        boasVindas(novo);
        return novo;
    }

    private String validarDadosBasicos(String nome, String email, String senha, String confirmacao,
                                       String telefone) throws AbrigoException {
        Validador.obrigatorios("Nome", nome, "E-mail", email, "Senha", senha, "Telefone", telefone);
        String emailValido = Validador.email(email);
        Validador.senha(senha);
        if (!senha.equals(confirmacao)) {
            throw new DadosObrigatoriosException("Confirmação de senha (as senhas não conferem)");
        }
        if (usuarios.buscarPorEmail(emailValido).isPresent()) {
            throw new DadosObrigatoriosException("E-mail (já existe uma conta com este e-mail)");
        }
        return emailValido;
    }

    private void boasVindas(Usuario usuario) {
        notificacoes.notificarUsuario(usuario, "Bem-vindo(a), " + usuario.getNome() + "!",
                "Sua conta de " + usuario.getTipo().getDescricao().toLowerCase() + " foi criada com sucesso.",
                TipoNotificacao.AVISO_GERAL);
        notificacoes.notificarPerfil(TipoUsuario.ADMINISTRADOR, "Novo usuário cadastrado",
                usuario.getNome() + " se cadastrou como " + usuario.getTipo().getDescricao() + ".",
                TipoNotificacao.AVISO_GERAL);
    }

   

    public Usuario autenticar(String email, String senha) throws AbrigoException {
        Validador.obrigatorios("E-mail", email, "Senha", senha);
        Usuario usuario = usuarios.buscarPorEmail(email)
                .orElseThrow(() -> new AutenticacaoException("E-mail ou senha incorretos."));
        if (!usuario.autenticar(senha)) {
            throw new AutenticacaoException("E-mail ou senha incorretos.");
        }
        if (!usuario.isAtivo()) {
            throw new AutenticacaoException("Esta conta está desativada. Procure a administração do abrigo.");
        }
        return usuario;
    }

   
    public void atualizarPerfil(Usuario executor, String nome, String telefone) throws AbrigoException {
        ControleAcesso.exigirLogin(executor);
        Validador.obrigatorios("Nome", nome, "Telefone", telefone);
        executor.setNome(nome.trim());
        executor.setTelefone(telefone.trim());
    }

    public void alterarSenha(Usuario executor, String atual, String nova, String confirmacao) throws AbrigoException {
        ControleAcesso.exigirLogin(executor);
        Validador.senha(nova);
        if (!nova.equals(confirmacao)) {
            throw new DadosObrigatoriosException("Confirmação de senha (as senhas não conferem)");
        }
        if (!executor.alterarSenha(atual, nova)) {
            throw new AutenticacaoException("A senha atual está incorreta.");
        }
    }

    
    public List<Usuario> listarTodos(Usuario executor) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_USUARIOS);
        return usuarios.listarTodos();
    }

    public List<Voluntario> listarVoluntarios() {
        return usuarios.listar(Voluntario.class);
    }

    public List<Veterinario> listarVeterinarios() {
        return usuarios.listar(Veterinario.class);
    }

    public Usuario buscar(int id) throws EntidadeNaoEncontradaException {
        return usuarios.buscarPorId(id).orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário", id));
    }

    public void alterarStatus(Usuario executor, int usuarioId, boolean ativo) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_USUARIOS);
        Usuario alvo = buscar(usuarioId);
        if (alvo.equals(executor) && !ativo) {
            throw new PermissaoNegadaException("Você não pode desativar a sua própria conta.");
        }
        if (!ativo && alvo.getTipo() == TipoUsuario.ADMINISTRADOR && contarAdminsAtivos() <= 1) {
            throw new PermissaoNegadaException("O sistema precisa de pelo menos um administrador ativo.");
        }
        alvo.setAtivo(ativo);
        notificacoes.notificarUsuario(alvo, "Situação da conta alterada",
                "Sua conta foi " + (ativo ? "reativada" : "desativada") + " por " + executor.getNome() + ".",
                TipoNotificacao.AVISO_GERAL);
    }

    public void redefinirSenha(Usuario executor, int usuarioId, String novaSenha) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_USUARIOS);
        Validador.senha(novaSenha);
        buscar(usuarioId).redefinirSenha(novaSenha);
    }

    public void remover(Usuario executor, int usuarioId) throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_USUARIOS);
        Usuario alvo = buscar(usuarioId);
        if (alvo.equals(executor)) {
            throw new PermissaoNegadaException("Você não pode remover a sua própria conta.");
        }
        if (alvo.getTipo() == TipoUsuario.ADMINISTRADOR && alvo.isAtivo() && contarAdminsAtivos() <= 1) {
            throw new PermissaoNegadaException("O sistema precisa de pelo menos um administrador ativo.");
        }
        if (possuiHistorico(alvo)) {
            throw new RegistroProtegidoException(alvo.getNome()
                    + " possui histórico no abrigo (participações, atendimentos ou adoções). Desative a conta em vez de removê-la.");
        }
        usuarios.remover(usuarioId);
    }

    private boolean possuiHistorico(Usuario usuario) {
        if (usuario instanceof Voluntario voluntario) {
            List<Atividade> todas = new ArrayList<>(db.getEventos().listarTodos());
            todas.addAll(db.getAtividades().listarTodos());
            boolean participou = todas.stream().flatMap(a -> a.getInscricoes().stream())
                    .anyMatch(i -> i.getVoluntario().equals(voluntario));
            boolean responsavel = !db.getAnimais().listarPorResponsavel(voluntario).isEmpty();
            boolean candidato = db.getCandidatos().buscarPorVoluntario(voluntario)
                    .map(c -> !db.getSolicitacoes().listarPorCandidato(c).isEmpty()).orElse(false);
            return participou || responsavel || candidato;
        }
        if (usuario instanceof Veterinario veterinario) {
            return !db.getConsultas().listarPorVeterinario(veterinario).isEmpty()
                    || !db.getVacinas().listarPorVeterinario(veterinario).isEmpty()
                    || !db.getTratamentos().listarPorVeterinario(veterinario).isEmpty()
                    || !db.getMedicamentos().listarPorVeterinario(veterinario).isEmpty()
                    || !db.getCirurgias().listarPorVeterinario(veterinario).isEmpty();
        }
        return db.getAdocoes().listarTodos().stream().anyMatch(a -> usuario.equals(a.getAprovadoPor()));
    }

    private long contarAdminsAtivos() {
        return usuarios.listarPorTipo(TipoUsuario.ADMINISTRADOR).stream().filter(Usuario::isAtivo).count();
    }
}
