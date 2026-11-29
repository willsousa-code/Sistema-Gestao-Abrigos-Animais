package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.adocao.SolicitacaoAdocao;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.ModeloTabela;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;


public class PainelMinhasSolicitacoes extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final ModeloTabela<SolicitacaoAdocao> modelo = new ModeloTabela<>(
            new String[]{"Nº", "Animal", "Data", "Compatibilidade", "Status", "Decisão em", "Resposta da equipe"},
            s -> new Object[]{s.getId(), s.getAnimal().getNome(), DataUtil.formatar(s.getDataSolicitacao()),
                    s.getPontuacaoCompatibilidade() + "%", s.getStatus(), DataUtil.formatar(s.getDataDecisao()),
                    s.getJustificativa()});
    private final JTable tabela = Componentes.tabela(modelo);

    public PainelMinhasSolicitacoes(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 12));
        this.sistema = sistema;
        this.usuario = usuario;
        setOpaque(false);
        add(Componentes.cabecalho("Minhas solicitações de adoção",
                "Acompanhe a análise dos seus pedidos. Você é notificado(a) a cada atualização."), BorderLayout.NORTH);
        tabela.getColumnModel().getColumn(0).setMaxWidth(50);
        tabela.getColumnModel().getColumn(6).setPreferredWidth(320);
        add(Componentes.rolagem(tabela), BorderLayout.CENTER);
        add(Componentes.linhaBotoes(
                new Botao("Cancelar solicitação", Tema.ERRO, true).aoClicar(e -> cancelar()),
                new Botao("Ver motivo informado", Tema.SECUNDARIA, true).aoClicar(e -> verMotivo()),
                new Botao("Editar perfil de adotante", Tema.TEXTO_SUAVE, true)
                        .aoClicar(e -> AcoesAdocao.editarPerfil(this, sistema, usuario))), BorderLayout.SOUTH);
    }

    @Override
    public void atualizar() {
        Componentes.executarComResultado(this, () -> sistema.adocoes().minhasSolicitacoes(usuario), modelo::setItens);
    }

    private SolicitacaoAdocao selecionada() {
        SolicitacaoAdocao s = modelo.getItem(Componentes.linhaSelecionada(tabela));
        if (s == null) {
            Componentes.mostrarErro(this, "Selecione uma solicitação.");
        }
        return s;
    }

    private void cancelar() {
        SolicitacaoAdocao s = selecionada();
        if (s != null && Componentes.confirmar(this, "Cancelar a solicitação de adoção de " + s.getAnimal().getNome() + "?")) {
            Componentes.executar(this, () -> sistema.adocoes().cancelar(usuario, s.getId()), "Solicitação cancelada.");
            atualizar();
        }
    }

    private void verMotivo() {
        SolicitacaoAdocao s = selecionada();
        if (s != null) {
            Componentes.mostrarInfo(this, "Solicitação nº " + s.getId(), "Motivo informado:\n" + s.getMotivo());
        }
    }
}
