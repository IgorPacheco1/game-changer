package io.github.igorpacheco1.gamechanger.discord;

import io.github.igorpacheco1.gamechanger.crafting.BuscaDeItens;
import io.github.igorpacheco1.gamechanger.crafting.Item;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import io.github.igorpacheco1.gamechanger.dados.EscolhasDeJogo;
import java.util.List;
import java.util.Optional;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.Command.Choice;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;

/** Recebe os comandos do Discord. */
final class Comandos extends ListenerAdapter {

    private static final int QUANTIDADE_MAXIMA = 1000;

    private final List<Jogo> jogos;
    private final EscolhasDeJogo escolhas;
    private final Mensagens mensagens;

    Comandos(List<Jogo> jogos, EscolhasDeJogo escolhas, Mensagens mensagens) {
        this.jogos = jogos;
        this.escolhas = escolhas;
        this.mensagens = mensagens;
    }

    static List<SlashCommandData> definicoes() {
        return List.of(
                Commands.slash("jogo", "Escolhe o jogo dos seus comandos"),
                Commands.slash("craft", "Mostra a receita e a matéria-prima de um item")
                        .addOptions(
                                new OptionData(OptionType.STRING, "item", "Item do jogo ativo", true, true),
                                new OptionData(OptionType.INTEGER, "quantidade", "Quantos você quer (padrão: 1)")
                                        .setRequiredRange(1, QUANTIDADE_MAXIMA)));
    }

    @Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent evento) {
        Jogo atual = jogoDe(evento.getUser().getId()).orElse(null);
        if (evento.getName().equals("craft") && atual != null) {
            craft(evento, atual);
            return;
        }
        evento.replyComponents(atual == null ? mensagens.escolhaUmJogo(jogos) : mensagens.jogoAtual(atual, jogos))
                .useComponentsV2()
                .setEphemeral(true)
                .queue();
    }

    private void craft(SlashCommandInteractionEvent evento, Jogo jogo) {
        Optional<Item> item = encontrar(jogo, evento.getOption("item", "", OptionMapping::getAsString));
        if (item.isEmpty()) {
            evento.reply("Não achei esse item em %s %s. Escolha uma das sugestões que aparecem ao digitar, ou troque de jogo com `/jogo`."
                            .formatted(jogo.emoji(), jogo.nome()))
                    .setEphemeral(true)
                    .queue();
            return;
        }
        int quantidade = evento.getOption("quantidade", 1, OptionMapping::getAsInt);
        evento.replyComponents(mensagens.craft(jogo, item.get(), quantidade)).useComponentsV2().queue();
    }

    @Override
    public void onButtonInteraction(ButtonInteractionEvent evento) {
        String[] partes = evento.getComponentId().split(":");
        switch (partes[0]) {
            case Mensagens.BOTAO_JOGO -> comSlug(partes[1]).ifPresent(novo -> trocarDeJogo(evento, novo));
            case Mensagens.BOTAO_ONDE_ACHAR -> comSlug(partes[1]).ifPresent(jogo -> evento
                    .replyComponents(mensagens.ondeAchar(jogo, jogo.item(partes[2]), Integer.parseInt(partes[3])))
                    .useComponentsV2()
                    .setEphemeral(true)
                    .queue());
            default -> {}
        }
    }

    private void trocarDeJogo(ButtonInteractionEvent evento, Jogo novo) {
        String usuario = evento.getUser().getId();
        Jogo anterior = jogoDe(usuario).orElse(null);
        escolhas.escolher(usuario, novo.slug());
        // setReplace tira a imagem do jogo anterior.
        evento.editComponents(mensagens.trocouDeJogo(anterior, novo, jogos))
                .useComponentsV2()
                .setReplace(true)
                .queue();
    }

    @Override
    public void onCommandAutoCompleteInteraction(CommandAutoCompleteInteractionEvent evento) {
        List<Choice> sugestoes = jogoDe(evento.getUser().getId())
                .map(jogo -> sugestoes(jogo, evento.getFocusedOption().getValue()))
                .orElse(List.of());
        evento.replyChoices(sugestoes).queue();
    }

    /** Só itens que têm receita, até o limite de 25 do Discord. */
    static List<Choice> sugestoes(Jogo jogo, String texto) {
        return BuscaDeItens.buscar(jogo, texto).stream()
                .filter(item -> !item.receitas().isEmpty())
                .limit(OptionData.MAX_CHOICES)
                .map(item -> new Choice(item.nomePt(), item.slug()))
                .toList();
    }

    /** Aceita o slug, que vem da sugestão, ou um nome digitado à mão. */
    static Optional<Item> encontrar(Jogo jogo, String texto) {
        return jogo.itens().stream()
                .filter(item -> item.slug().equals(texto))
                .findFirst()
                .or(() -> texto.isBlank()
                        ? Optional.empty()
                        : BuscaDeItens.buscar(jogo, texto).stream().findFirst());
    }

    private Optional<Jogo> jogoDe(String usuario) {
        return escolhas.de(usuario).flatMap(this::comSlug);
    }

    private Optional<Jogo> comSlug(String slug) {
        return jogos.stream().filter(jogo -> jogo.slug().equals(slug)).findFirst();
    }
}
