package io.github.igorpacheco1.gamechanger.discord;

import io.github.igorpacheco1.gamechanger.crafting.BuscaDeItens;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.selections.SelectOption;
import net.dv8tion.jda.api.components.selections.StringSelectMenu;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;

/**
 * Um comando que só existe em um jogo, como {@code /planeta}. A pessoa escolhe uma opção de uma lista fixa.
 *
 * @param descricao aparece na lista de comandos do Discord, na ajuda e no /jogo
 * @param parametro nome do campo que a pessoa preenche
 * @param comQuantidade se o comando também pede uma quantidade
 * @param exemplo slug da opção que a ajuda usa
 * @param resposta recebe o slug da opção e a quantidade
 */
record ComandoDeJogo(
        Jogo jogo,
        String nome,
        String descricao,
        String parametro,
        boolean comQuantidade,
        String exemplo,
        List<Opcao> opcoes,
        BiFunction<String, Integer, Container> resposta) {

    static final String BOTAO_VER = "ver";
    static final String BOTAO_TROCAR_E_VER = "trocar";

    record Opcao(String slug, String nome) {}

    /** Comandos próprios de cada jogo. Jogo sem comandos próprios funciona normalmente, com os comuns. */
    static List<ComandoDeJogo> todos(List<Jogo> jogos, Icones icones) {
        return jogos.stream()
                .flatMap(jogo -> (switch (jogo.slug()) {
                    case "astroneer" -> new ComandosAstroneer(jogo, icones).todos();
                    case "core-keeper" -> new ComandosCoreKeeper(jogo, icones).todos();
                    default -> List.<ComandoDeJogo>of();
                }).stream())
                .toList();
    }

    SlashCommandData definicao() {
        var comando = Commands.slash(nome, descricao + " (" + jogo.nome() + ")")
                .addOptions(new OptionData(OptionType.STRING, parametro, "Escolha uma sugestão", true, true));
        return comQuantidade ? comando.addOptions(Comandos.quantidade()) : comando;
    }

    Container responder(Opcao opcao, int quantidade) {
        return resposta.apply(opcao.slug(), quantidade);
    }

    /** Opções que contêm o texto, sem ligar para acentos. As que começam com ele vêm primeiro. */
    List<Opcao> buscar(String texto) {
        String procurado = BuscaDeItens.normalizar(texto);
        return opcoes.stream()
                .filter(opcao -> BuscaDeItens.normalizar(opcao.nome()).contains(procurado))
                .sorted(Comparator.comparing(opcao -> !BuscaDeItens.normalizar(opcao.nome()).startsWith(procurado)))
                .toList();
    }

    Optional<Opcao> comSlug(String slug) {
        return opcoes.stream().filter(opcao -> opcao.slug().equals(slug)).findFirst();
    }

    /** Aceita o slug, que vem da sugestão, ou um nome digitado à mão. */
    Optional<Opcao> encontrar(String texto) {
        return comSlug(texto)
                .or(() -> texto.isBlank() ? Optional.empty() : buscar(texto).stream().findFirst());
    }

    /** Id de um botão que abre este ou outro comando: {@code ver:planeta:glacio:1}. */
    static String id(String acao, String comando, String opcao, int quantidade) {
        return String.join(":", acao, comando, opcao, String.valueOf(quantidade));
    }

    static Button botao(String comando, String opcao, String texto) {
        return Button.secondary(id(BOTAO_VER, comando, opcao, 1), texto);
    }

    /** Lista para ver outra opção sem escrever o comando de novo. */
    static ActionRow lista(String comando, String titulo, List<Opcao> opcoes, String atual, int quantidade) {
        return ActionRow.of(StringSelectMenu.create(BOTAO_VER + ":" + comando + ":" + quantidade)
                .setPlaceholder(titulo)
                .addOptions(opcoes.stream()
                        .filter(opcao -> !opcao.slug().equals(atual))
                        .map(opcao -> SelectOption.of(opcao.nome(), opcao.slug()))
                        .toList())
                .build());
    }
}
