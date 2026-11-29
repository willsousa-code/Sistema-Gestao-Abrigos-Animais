package br.ufc.crateus.abrigo.view;

import br.ufc.crateus.abrigo.model.adocao.Candidato;
import br.ufc.crateus.abrigo.model.adocao.ResultadoCompatibilidade;
import br.ufc.crateus.abrigo.model.adocao.TipoMoradia;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.animal.Especie;
import br.ufc.crateus.abrigo.model.animal.Porte;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;
import br.ufc.crateus.abrigo.service.DadosCandidato;
import br.ufc.crateus.abrigo.service.Sistema;
import br.ufc.crateus.abrigo.view.componentes.Componentes;
import br.ufc.crateus.abrigo.view.componentes.Formulario;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Component;
import java.util.Optional;


public final class AcoesAdocao {

    private AcoesAdocao() {
    }

    
    public static boolean solicitar(Component pai, Sistema sistema, Usuario usuario, Animal animal) {
        if (!(usuario instanceof Voluntario voluntario)) {
            Componentes.mostrarErro(pai, "Somente voluntários solicitam adoção por esta tela. "
                    + "Administradores registram pedidos de candidatos externos em Adoções > Candidatos.");
            return false;
        }
        Optional<Candidato> perfil = sistema.adocoes().obterPerfilAdotante(voluntario);
        if (perfil.isEmpty()) {
            Componentes.mostrarInfo(pai, "Perfil de adotante",
                    "Antes da primeira solicitação, preencha o seu perfil de adotante.\n"
                            + "Ele é usado pelo sistema inteligente de compatibilidade.");
        }
        Candidato candidato = perfil.orElseGet(() -> editarPerfil(pai, sistema, usuario));
        if (candidato == null) {
            return false;
        }

        ResultadoCompatibilidade compatibilidade = sistema.compatibilidade().calcular(candidato, animal);
        StringBuilder detalhes = new StringBuilder("Compatibilidade com " + animal.getNome() + ": <b>"
                + compatibilidade.getPontuacao() + "% (" + compatibilidade.getClassificacao() + ")</b><br>");
        compatibilidade.getJustificativas().forEach(j -> detalhes.append("• ").append(j).append("<br>"));

        JTextArea motivo = Componentes.areaTexto(4, 30);
        Formulario formulario = new Formulario()
                .dica(detalhes.toString())
                .adicionar("Por que deseja adotar? *", motivo);
        return formulario.exibir(pai, "Solicitar adoção de " + animal.getNome(), () -> {
            sistema.adocoes().solicitar(usuario, animal.getId(), candidato.getId(), motivo.getText());
            Componentes.mostrarSucesso(pai, "Solicitação enviada! Você será notificado(a) quando a equipe analisar o pedido.");
        });
    }

    
    public static Candidato editarPerfil(Component pai, Sistema sistema, Usuario usuario) {
        Optional<Candidato> atual = usuario instanceof Voluntario v ? sistema.adocoes().obterPerfilAdotante(v)
                : Optional.empty();
        JTextField telefone = Componentes.campo(atual.map(Candidato::getTelefone).orElse(usuario.getTelefone()));
        JTextField cidade = Componentes.campo(atual.map(Candidato::getCidade).orElse("Crateús"));
        JComboBox<Object> moradia = Componentes.combo(null, (Object[]) TipoMoradia.values());
        JComboBox<Object> especie = Componentes.combo("Indiferente", (Object[]) Especie.values());
        JComboBox<Object> porte = Componentes.combo("Indiferente", (Object[]) Porte.values());
        JCheckBox outrosAnimais = new JCheckBox("Já tenho outros animais");
        JCheckBox criancas = new JCheckBox("Moram crianças na casa");
        JCheckBox experiencia = new JCheckBox("Tenho experiência com animais");
        JCheckBox tratamento = new JCheckBox("Aceito animal em tratamento");
        atual.ifPresent(c -> {
            moradia.setSelectedItem(c.getTipoMoradia());
            if (c.getEspeciePreferida() != null) {
                especie.setSelectedItem(c.getEspeciePreferida());
            }
            if (c.getPortePreferido() != null) {
                porte.setSelectedItem(c.getPortePreferido());
            }
            outrosAnimais.setSelected(c.isPossuiOutrosAnimais());
            criancas.setSelected(c.isTemCriancas());
            experiencia.setSelected(c.isExperienciaComAnimais());
            tratamento.setSelected(c.isAceitaAnimalEmTratamento());
        });
        Candidato[] salvo = new Candidato[1];
        new Formulario()
                .dica("Essas informações ajudam a equipe a encontrar o animal ideal para você.")
                .adicionar("Telefone *", telefone)
                .adicionar("Cidade *", cidade)
                .adicionar("Tipo de moradia *", moradia)
                .adicionar("Espécie preferida", especie)
                .adicionar("Porte preferido", porte)
                .adicionar("", outrosAnimais)
                .adicionar("", criancas)
                .adicionar("", experiencia)
                .adicionar("", tratamento)
                .exibir(pai, "Meu perfil de adotante", () -> salvo[0] = sistema.adocoes().salvarPerfilAdotante(usuario,
                        new DadosCandidato()
                                .setTelefone(telefone.getText())
                                .setCidade(cidade.getText())
                                .setTipoMoradia(Componentes.selecionado(moradia, TipoMoradia.class))
                                .setEspeciePreferida(Componentes.selecionado(especie, Especie.class))
                                .setPortePreferido(Componentes.selecionado(porte, Porte.class))
                                .setPossuiOutrosAnimais(outrosAnimais.isSelected())
                                .setTemCriancas(criancas.isSelected())
                                .setExperiencia(experiencia.isSelected())
                                .setAceitaAnimalEmTratamento(tratamento.isSelected())));
        return salvo[0];
    }
}
