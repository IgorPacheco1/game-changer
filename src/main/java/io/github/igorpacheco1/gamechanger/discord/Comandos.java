package io.github.igorpacheco1.gamechanger.discord;

import io.github.igorpacheco1.gamechanger.crafting.BuscaDeItens;
import io.github.igorpacheco1.gamechanger.crafting.Item;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import io.github.igorpacheco1.gamechanger.dados.EscolhasDeJogo;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.callbacks.IReplyCallback;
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
    private final List<ComandoDeJogo> doJogo;
    private final EscolhasDeJogo escolhas;
    private final Mensagens mensagens;

    Comandos(List<Jogo> jogos, List<ComandoDeJogo> doJogo, EscolhasDeJogo escolhas, Mensagens mensagens) {
        this.jogos = jogos;
        this.doJogo = doJogo;
        this.escolhas = escolhas;
        this.mensagens = mensagens;
    }

    static List<SlashCommandData> definicoes(List<ComandoDeJogo> doJogo) {
        return Stream.concat(comuns().stream(), doJogo.stream().map(ComandoDeJogo::definicao)).toList();
    }

    /** Comandos que funcionam em qualquer jogo. */
    private static List<SlashCommandData> comuns() {
        return List.of(
                Commands.slash("ajuda", "Ensina a usar o bot, com exemplos"),
                Commands.slash("jogo", "Escolhe o jogo dos seus comandos"),
                Commands.slash("craft", "Mostra o que pegar e como fabricar um item")
                        .addOptions(
                                new OptionData(OptionType.STRING, "item", "Item do jogo ativo", true, true),
                                quantidade()),
                Commands.slash("item", "Mostra onde achar um item, como fazer e para que serve")
                        .addOptions(new OptionData(OptionType.STRING, "item", "Item do jogo ativo", true, true)));
    }

    static OptionData quantidade() {
        return new OptionData(OptionType.INTEGER, "quantidade", "Quantos você quer (padrão: 1)")
                .setRequiredRange(1, QUANTIDADE_MAXIMA);
    }

    @Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent evento) {
        Jogo atual = jogoDe(evento.getUser().getId()).orElse(null);
        var proprio = comando(evento.getName());
        if (proprio.isPresent()) {
            consultar(evento, proprio.get(), atual);
        } else if (evento.getName().equals("ajuda")) {
            responderSoParaQuemPediu(evento, mensagens.ajuda(jogos, atual));
        } else if (atual == null || evento.getName().equals("jogo")) {
            responderSoParaQuemPediu(evento, telaDeJogos(atual));
        } else {
            consultar(evento, atual);
        }
    }

    private void consultar(SlashCommandInteractionEvent evento, ComandoDeJogo comando, Jogo atual) {
        var opcao = comando.encontrar(evento.getOption(comando.parametro(), "", OptionMapping::getAsString));
        int quantidade = evento.getOption("quantidade", 1, OptionMapping::getAsInt);
        if (opcao.isEmpty()) {
            evento.reply("Não achei isso em %s %s. Escolha uma das sugestões que aparecem ao digitar."
                            .formatted(comando.jogo().emoji(), comando.jogo().nome()))
                    .setEphemeral(true)
                    .queue();
        } else if (comando.jogo().equals(atual)) {
            evento.replyComponents(comando.responder(opcao.get(), quantidade)).useComponentsV2().queue();
        } else {
            responderSoParaQuemPediu(evento, mensagens.outroJogo(comando, opcao.get(), quantidade, atual));
        }
    }

    private void consultar(SlashCommandInteractionEvent evento, Jogo jogo) {
        Optional<Item> item = encontrar(jogo, evento.getOption("item", "", OptionMapping::getAsString));
        if (item.isEmpty()) {
            evento.reply("Não achei esse item em %s %s. Escolha uma das sugestões que aparecem ao digitar, ou troque de jogo com `/jogo`."
                            .formatted(jogo.emoji(), jogo.nome()))
                    .setEphemeral(true)
                    .queue();
            return;
        }
        Container resposta = evento.getName().equals("item")
                ? mensagens.item(jogo, item.get())
                : mensagens.craft(jogo, item.get(), evento.getOption("quantidade", 1, OptionMapping::getAsInt));
        evento.replyComponents(resposta).useComponentsV2().queue();
    }

    @Override
    public void onButtonInteraction(ButtonInteractionEvent evento) {
        Jogo atual = jogoDe(evento.getUser().getId()).orElse(null);
        String[] partes = evento.getComponentId().split(":");
        switch (partes[0]) {
            case Mensagens.BOTAO_AJUDA -> responderSoParaQuemPediu(evento, mensagens.ajuda(jogos, atual));
            case Mensagens.BOTAO_JOGOS -> responderSoParaQuemPediu(evento, telaDeJogos(atual));
            case Mensagens.BOTAO_APAGAR -> {
                escolhas.apagar(evento.getUser().getId());
                evento.reply("Pronto, apaguei o jogo que você tinha escolhido. Era o único dado seu guardado aqui.")
                        .setEphemeral(true)
                        .queue();
            }
            case Mensagens.BOTAO_FICAR -> evento.editComponents(TextDisplay.of("Certo, seu jogo ativo não mudou."))
                    .useComponentsV2()
                    .queue();
            case ComandoDeJogo.BOTAO_VER, ComandoDeJogo.BOTAO_TROCAR_E_VER -> Consulta.ler(evento.getComponentId(), doJogo)
                    .ifPresentOrElse(consulta -> responderBotao(evento, consulta), () -> avisarBotaoAntigo(evento));
            case Mensagens.BOTAO_JOGO -> comSlug(partes[1])
                    .ifPresentOrElse(novo -> trocarDeJogo(evento, atual, novo), () -> avisarBotaoAntigo(evento));
            default -> Pedido.ler(evento.getComponentId(), jogos)
                    .ifPresentOrElse(pedido -> responderBotao(evento, pedido), () -> avisarBotaoAntigo(evento));
        }
    }

    /** O que um botão de comando próprio pede: {@code ver:planeta:glacio:1}. */
    record Consulta(String acao, ComandoDeJogo comando, ComandoDeJogo.Opcao opcao, int quantidade) {

        /** Vazio se o botão for de uma versão antiga. */
        static Optional<Consulta> ler(String id, List<ComandoDeJogo> comandos) {
            String[] partes = id.split(":");
            if (partes.length != 4) {
                return Optional.empty();
            }
            return comandos.stream()
                    .filter(comando -> comando.nome().equals(partes[1]))
                    .flatMap(comando -> comando.comSlug(partes[2]).stream()
                            .map(opcao -> new Consulta(partes[0], comando, opcao, Integer.parseInt(partes[3]))))
                    .findFirst();
        }

        Container resposta() {
            return comando.responder(opcao, quantidade);
        }
    }

    private void responderBotao(ButtonInteractionEvent evento, Consulta consulta) {
        if (consulta.acao().equals(ComandoDeJogo.BOTAO_VER)) {
            responderSoParaQuemPediu(evento, consulta.resposta());
            return;
        }
        Jogo novo = consulta.comando().jogo();
        escolhas.escolher(evento.getUser().getId(), novo.slug());
        evento.editComponents(
                        TextDisplay.of("%s Agora você está em **%s**.".formatted(novo.emoji(), novo.nome())),
                        consulta.resposta())
                .useComponentsV2()
                .setReplace(true)
                .queue();
    }

    /** A lista troca a mensagem de quem pediu. Para as outras pessoas, a resposta vem separada. */
    @Override
    public void onStringSelectInteraction(StringSelectInteractionEvent evento) {
        String[] partes = evento.getComponentId().split(":");
        String id = partes.length == 3
                ? ComandoDeJogo.id(partes[0], partes[1], evento.getValues().getFirst(), Integer.parseInt(partes[2]))
                : "";
        Consulta.ler(id, doJogo).ifPresentOrElse(consulta -> {
            var origem = evento.getMessage().getInteractionMetadata();
            if (origem != null && origem.getUser().equals(evento.getUser())) {
                evento.editComponents(consulta.resposta()).useComponentsV2().setReplace(true).queue();
            } else {
                responderSoParaQuemPediu(evento, consulta.resposta());
            }
        }, () -> avisarBotaoAntigo(evento));
    }

    private void responderBotao(ButtonInteractionEvent evento, Pedido pedido) {
        switch (pedido.acao()) {
            case Mensagens.BOTAO_FALTA -> evento.replyModal(mensagens.perguntarOQueTem(pedido)).queue();
            case Mensagens.BOTAO_ONDE_ACHAR -> responderSoParaQuemPediu(
                    evento, mensagens.ondeAchar(pedido.jogo(), pedido.item(), pedido.quantidade()));
            case Mensagens.BOTAO_ITEM -> responderSoParaQuemPediu(
                    evento, mensagens.item(pedido.jogo(), pedido.item()));
            case Mensagens.BOTAO_CRAFT -> responderSoParaQuemPediu(
                    evento, mensagens.craft(pedido.jogo(), pedido.item(), pedido.quantidade()));
            default -> avisarBotaoAntigo(evento);
        }
    }

    @Override
    public void onModalInteraction(ModalInteractionEvent evento) {
        String texto = evento.getValue(Mensagens.CAMPO_TENHO).getAsString();
        Pedido.ler(evento.getModalId(), jogos)
                .ifPresentOrElse(
                        pedido -> responderSoParaQuemPediu(evento, mensagens.falta(pedido, texto)),
                        () -> avisarBotaoAntigo(evento));
    }

    private void trocarDeJogo(ButtonInteractionEvent evento, Jogo anterior, Jogo novo) {
        escolhas.escolher(evento.getUser().getId(), novo.slug());
        // setReplace tira a imagem do jogo anterior.
        evento.editComponents(mensagens.trocouDeJogo(anterior, novo, jogos))
                .useComponentsV2()
                .setReplace(true)
                .queue();
    }

    private Container telaDeJogos(Jogo atual) {
        return atual == null ? mensagens.escolhaUmJogo(jogos) : mensagens.jogoAtual(atual, jogos);
    }

    private static void responderSoParaQuemPediu(IReplyCallback evento, Container resposta) {
        evento.replyComponents(resposta).useComponentsV2().setEphemeral(true).queue();
    }

    private static void avisarBotaoAntigo(IReplyCallback evento) {
        evento.reply("Esse botão é de uma versão antiga do bot. Use o comando de novo.").setEphemeral(true).queue();
    }

    @Override
    public void onCommandAutoCompleteInteraction(CommandAutoCompleteInteractionEvent evento) {
        var proprio = comando(evento.getName());
        if (proprio.isPresent()) {
            evento.replyChoices(proprio.get().buscar(evento.getFocusedOption().getValue()).stream()
                            .limit(OptionData.MAX_CHOICES)
                            .map(opcao -> new Choice(opcao.nome(), opcao.slug()))
                            .toList())
                    .queue();
            return;
        }
        List<Choice> sugestoes = jogoDe(evento.getUser().getId())
                .map(jogo -> sugestoes(jogo, evento.getFocusedOption().getValue(), evento.getName().equals("craft")))
                .orElse(List.of());
        evento.replyChoices(sugestoes).queue();
    }

    /** Até o limite de 25 do Discord. */
    static List<Choice> sugestoes(Jogo jogo, String texto, boolean soComReceita) {
        return BuscaDeItens.buscar(jogo, texto).stream()
                .filter(item -> !soComReceita || !item.receitas().isEmpty())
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

    private Optional<ComandoDeJogo> comando(String nome) {
        return doJogo.stream().filter(comando -> comando.nome().equals(nome)).findFirst();
    }

    private Optional<Jogo> jogoDe(String usuario) {
        return escolhas.de(usuario).flatMap(this::comSlug);
    }

    private Optional<Jogo> comSlug(String slug) {
        return jogos.stream().filter(jogo -> jogo.slug().equals(slug)).findFirst();
    }
}
