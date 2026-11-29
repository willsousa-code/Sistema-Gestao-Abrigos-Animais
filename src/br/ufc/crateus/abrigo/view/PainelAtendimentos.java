package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.saude.Consulta;
import br.ufc.crateus.abrigo.model.saude.StatusConsulta;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.util.DataUtil;
import br.ufc.crateus.abrigo.util.Validador;
import br.ufc.crateus.abrigo.view.componentes.Botao;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.Formulario;
import br.ufc.crateus.abrigo.view.componentes.ModeloTabela;
import br.ufc.crateus.abrigo.view.componentes.Tema;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.util.List;


public class PainelAtendimentos extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Usuario usuario;
    private final JComboBox<Object> filtro = Componentes.combo("Todas as consultas", (Object[]) StatusConsulta.values());
    private final ModeloTabela<Consulta> modelo = new ModeloTabela<>(
            new String[]{"Data e hora", "Animal", "Motivo", "Diagnóstico", "Peso", "Veterinário", "Status"},
            c -> new Object[]{DataUtil.formatar(c.getDataHora()), c.getAnimal().getNome(), c.getMotivo(),
                    c.getDiagnostico(), c.getPesoKg() > 0 ? String.format("%.1f kg", c.getPesoKg()) : "-",
                    c.getVeterinario().getNome(), c.getStatus()});
    private final JTable tabela = Componentes.tabela(modelo);

    public PainelAtendimentos(Sistema sistema, Usuario usuario) {
        super(new BorderLayout(0, 12));
        this.sistema = sistema;
        this.usuario = usuario;
        setOpaque(false);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(Componentes.cabecalho("Atendimentos e consultas",
                "Registre atendimentos realizados ou agende consultas futuras."), BorderLayout.WEST);
        JPanel direita = Componentes.linhaBotoes(Componentes.texto("Mostrar:"), filtro);
        topo.add(direita, BorderLayout.EAST);
        filtro.addActionListener(e -> atualizar());
        add(topo, BorderLayout.NORTH);
        add(Componentes.rolagem(tabela), BorderLayout.CENTER);
        add(Componentes.linhaBotoes(
                new Botao("Registrar atendimento", Tema.PRIMARIA).aoClicar(e -> {
                    if (AcoesSaude.registrarConsulta(this, sistema, usuario, null)) {
                        atualizar();
                    }
                }),
                new Botao("Concluir consulta agendada", Tema.SUCESSO, true).aoClicar(e -> concluir()),
                new Botao("Cancelar consulta agendada", Tema.ERRO, true).aoClicar(e -> cancelar())), BorderLayout.SOUTH);
    }

    @Override
    public void atualizar() {
        StatusConsulta status = Componentes.selecionado(filtro, StatusConsulta.class);
        Componentes.executarComResultado(this, () -> sistema.saude().listarConsultas(usuario), lista -> {
            List<Consulta> filtrada = status == null ? lista : lista.stream().filter(c -> c.getStatus() == status).toList();
            modelo.setItens(filtrada);
        });
    }

    private Consulta selecionada() {
        Consulta c = modelo.getItem(Componentes.linhaSelecionada(tabela));
        if (c == null) {
            Componentes.mostrarErro(this, "Selecione uma consulta.");
        }
        return c;
    }

    private void concluir() {
        Consulta c = selecionada();
        if (c == null) {
            return;
        }
        JTextField diagnostico = Componentes.campo(24);
        JTextField peso = Componentes.campo(8);
        new Formulario()
                .dica("Consulta de <b>" + c.getAnimal().getNome() + "</b> - " + c.getMotivo())
                .adicionar("Diagnóstico *", diagnostico)
                .adicionar("Peso (kg)", peso)
                .exibir(this, "Concluir consulta", () -> {
                    sistema.saude().concluirConsulta(usuario, c.getId(), diagnostico.getText(),
                            Validador.decimalOpcional(peso.getText(), "Peso"));
                    Componentes.mostrarSucesso(this, "Consulta concluída.");
                });
        atualizar();
    }

    private void cancelar() {
        Consulta c = selecionada();
        if (c != null && Componentes.confirmar(this, "Cancelar a consulta de " + c.getAnimal().getNome() + "?")) {
            Componentes.executar(this, () -> sistema.saude().cancelarConsulta(usuario, c.getId()), "Consulta cancelada.");
            atualizar();
        }
    }
}
