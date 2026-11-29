package br.ufc.crateus.abrigo.view.area;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.model.animal.EstadoSaude;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.Constantes;
import br.ufc.crateus.abrigo.view.JanelaPrincipal;
import br.ufc.crateus.abrigo.view.PainelAtendimentos;
import br.ufc.crateus.abrigo.view.PainelClinico;
import br.ufc.crateus.abrigo.view.PainelRelatorioMedico;
import br.ufc.crateus.abrigo.view.PainelTratamentos;
import br.ufc.crateus.abrigo.view.PainelVacinacao;
import br.ufc.crateus.abrigo.view.componentes.CartaoIndicador;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import java.util.List;

/** Área do Veterinário: animais, atendimentos, tratamentos, vacinação e relatórios médicos. */
public class AreaVeterinario extends AreaUsuario {

    private static final long serialVersionUID = 1L;

    public AreaVeterinario(JanelaPrincipal janela, Sistema sistema, Usuario usuario) {
        super(janela, sistema, usuario);
    }

    @Override
    public String getTituloArea() {
        return "Área do Veterinário";
    }

    @Override
    protected void registrarMenu() {
        adicionarItem("1  Consultar animais", new PainelClinico(sistema, usuario));
        adicionarItem("2  Registrar atendimento", new PainelAtendimentos(sistema, usuario));
        adicionarItem("3  Atualizar tratamento", new PainelTratamentos(sistema, usuario));
        adicionarItem("4  Registrar vacinação", new PainelVacinacao(sistema, usuario));
        adicionarItem("5  Emitir relatório médico", new PainelRelatorioMedico(sistema, usuario));
    }

    @Override
    public List<CartaoIndicador> criarIndicadores() {
        int agendadas = 0;
        int tratamentos = 0;
        try {
            agendadas = sistema.saude().listarConsultasAgendadas(usuario).size();
            tratamentos = sistema.saude().listarTratamentosAtivos(usuario).size();
        } catch (AbrigoException ignorada) {
            // indicadores ficam zerados
        }
        long criticos = sistema.animais().listarTodos().stream()
                .filter(a -> a.getEstadoSaude() == EstadoSaude.CRITICO).count();
        return List.of(
                new CartaoIndicador("Animais em tratamento", String.valueOf(sistema.animais().listarEmTratamento().size()),
                        Tema.ALERTA),
                new CartaoIndicador("Estado crítico", String.valueOf(criticos), Tema.ERRO),
                new CartaoIndicador("Tratamentos ativos", String.valueOf(tratamentos), Tema.SECUNDARIA),
                new CartaoIndicador("Consultas agendadas", String.valueOf(agendadas), Tema.INFO),
                new CartaoIndicador("Vacinas a vencer (" + Constantes.DIAS_ALERTA_VACINA + "d)",
                        String.valueOf(sistema.vacinas().listarProximasDoVencimento(Constantes.DIAS_ALERTA_VACINA).size()),
                        Tema.PRIMARIA));
    }
}
