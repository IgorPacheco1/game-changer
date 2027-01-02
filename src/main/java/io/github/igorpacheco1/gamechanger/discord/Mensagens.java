package io.github.igorpacheco1.gamechanger.discord;

import io.github.igorpacheco1.gamechanger.crafting.CalculadoraDeCraft;
import io.github.igorpacheco1.gamechanger.crafting.Craft;
import io.github.igorpacheco1.gamechanger.crafting.Craft.Etapa;
import io.github.igorpacheco1.gamechanger.crafting.Inventario;
import io.github.igorpacheco1.gamechanger.crafting.Item;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import io.github.igorpacheco1.gamechanger.crafting.Receita;
import java.awt.Color;
import java.net.URI;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.label.Label;
import net.dv8tion.jda.api.components.mediagallery.MediaGallery;
import net.dv8tion.jda.api.components.mediagallery.MediaGalleryItem;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.components.textinput.TextInput;
import net.dv8tion.jda.api.components.textinput.TextInputStyle;
import net.dv8tion.jda.api.components.thumbnail.Thumbnail;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.modals.Modal;
import net.dv8tion.jda.api.utils.FileUpload;

/** Monta as respostas do bot. Toda resposta de um jogo usa a cor dele e mostra o nome. */
final class Mensagens {

    static final String BOTAO_AJUDA = "ajuda";
    static final String BOTAO_APAGAR = "apagar";
    static final String BOTAO_JOGOS = "jogos";
    static final String BOTAO_JOGO = "jogo";
    static final String BOTAO_CRAFT = "craft";
    static final String BOTAO_ITEM = "item";
    static final String BOTAO_FALTA = "falta";
    static final String BOTAO_ONDE_ACHAR = "onde";
    static final String BOTAO_FICAR = "ficar";
    static final String CAMPO_TENHO = "tenho";

    private static final String PRIVACIDADE =
            "https://github.com/IgorPacheco1/game-changer/blob/main/PRIVACIDADE.md";
    private static final int BOTOES_POR_LINHA = 5;
    private static final int MAXIMO_DE_USOS = 10;

    private final Icones icones;
    private final Atalhos atalhos;
    private final List<ComandoDeJogo> comandos;

    Mensagens(Icones icones, Atalhos atalhos, List<ComandoDeJogo> comandos) {
        this.icones = icones;
        this.atalhos = atalhos;
        this.comandos = comandos;
    }

    /** @param atual null se a pessoa ainda não escolheu um jogo */
    Container ajuda(List<Jogo> jogos, Jogo atual) {
        List<ContainerChildComponent> partes = new ArrayList<>();
        if (atual == null) {
            partes.add(TextDisplay.of("## Como usar o Game Changer\nPrimeiro, escolha o jogo que você está jogando:"));
            partes.addAll(botoesDeJogos(jogos, null));
            partes.add(Separator.createDivider(Separator.Spacing.SMALL));
            partes.add(TextDisplay.of(ajudaDoJogo("")));
            partes.add(TextDisplay.of(ajudaDoCraft("")));
            partes.add(TextDisplay.of(ajudaDoItem("")));
            partes.add(TextDisplay.of("Cada jogo também tem comandos só dele. Escolha um jogo para ver."));
            partes.add(ActionRow.of(Button.link(PRIVACIDADE, "Privacidade")));
            return Container.of(partes);
        }

        Item exemplo = atual.item(atual.exemplo());
        Item ingrediente = CalculadoraDeCraft.calcular(atual, exemplo.slug(), 1).materiaPrima().keySet().iterator().next();
        partes.add(TextDisplay.of("## Como usar o Game Changer\nToque em um comando azul para usar, ou no botão ao lado para ver um exemplo."));
        partes.add(Separator.createDivider(Separator.Spacing.SMALL));
        partes.add(Section.of(
                Button.secondary(BOTAO_JOGOS, "Trocar de jogo"),
                TextDisplay.of(ajudaDoJogo("\nAgora você está em **" + atual.nome() + "**."))));
        partes.add(Section.of(
                Button.secondary(new Pedido(BOTAO_CRAFT, atual, exemplo, 1).id(), "Ver exemplo"),
                TextDisplay.of(ajudaDoCraft("\nExemplo: `/craft item: " + exemplo.nomePt() + "`"))));
        partes.add(Section.of(
                Button.secondary(new Pedido(BOTAO_ITEM, atual, ingrediente, 1).id(), "Ver exemplo"),
                TextDisplay.of(ajudaDoItem("\nExemplo: `/item item: " + ingrediente.nomePt() + "`"))));
        List<ComandoDeJogo> proprios = comandosDe(atual);
        if (!proprios.isEmpty()) {
            partes.add(Separator.createDivider(Separator.Spacing.SMALL));
            proprios.forEach(comando -> partes.add(ajudaDoComando(comando)));
        }
        partes.add(Separator.createDivider(Separator.Spacing.SMALL));
        partes.add(TextDisplay.of("-# Comece a escrever o nome do item e escolha uma sugestão. Pode ser em português ou em inglês."));
        partes.add(ActionRow.of(
                Button.link(PRIVACIDADE, "Privacidade"), Button.secondary(BOTAO_APAGAR, "Apagar meus dados")));
        return Container.of(partes).withAccentColor(Color.decode(atual.cor()));
    }

    private List<ComandoDeJogo> comandosDe(Jogo jogo) {
        return comandos.stream().filter(comando -> comando.jogo().equals(jogo)).toList();
    }

    private Section ajudaDoComando(ComandoDeJogo comando) {
        String exemplo = comando.comSlug(comando.exemplo()).orElseThrow().nome();
        return Section.of(
                ComandoDeJogo.botao(comando.nome(), comando.exemplo(), "Ver exemplo"),
                TextDisplay.of("### %s\n%s.\nExemplo: `/%s %s: %s`".formatted(
                        atalhos.de(comando.nome()), comando.descricao(), comando.nome(), comando.parametro(), exemplo)));
    }

    /** @param atual null se a pessoa ainda não escolheu um jogo */
    Container outroJogo(ComandoDeJogo comando, ComandoDeJogo.Opcao opcao, int quantidade, Jogo atual) {
        String trocar = ComandoDeJogo.id(
                ComandoDeJogo.BOTAO_TROCAR_E_VER, comando.nome(), opcao.slug(), quantidade);
        List<Button> botoes = new ArrayList<>();
        botoes.add(Button.primary(trocar, (atual == null ? "Escolher " : "Trocar para ") + comando.jogo().nome()));
        if (atual != null) {
            botoes.add(Button.secondary(BOTAO_FICAR, "Ficar em " + atual.nome()));
        }
        return Container.of(
                        TextDisplay.of("## /%s é do %s\n%s\nVocê pediu: **%s**.".formatted(
                                comando.nome(), comando.jogo().nome(),
                                atual == null
                                        ? "Você ainda não escolheu um jogo."
                                        : "Seu jogo ativo é " + atual.nome() + ".",
                                opcao.nome())),
                        ActionRow.of(botoes))
                .withAccentColor(Color.decode(comando.jogo().cor()));
    }

    private String ajudaDoJogo(String extra) {
        return "### " + atalhos.de("jogo") + "\nEscolhe o jogo dos seus comandos. Vale em qualquer servidor." + extra;
    }

    private String ajudaDoCraft(String extra) {
        return "### " + atalhos.de("craft") + "\nMostra o que pegar e o que fazer em cada bancada. "
                + "No resultado, **O que falta?** desconta o que você já tem." + extra;
    }

    private String ajudaDoItem(String extra) {
        return "### " + atalhos.de("item") + "\nMostra onde achar um item, como fazer e para que serve." + extra;
    }

    Container escolhaUmJogo(List<Jogo> jogos) {
        List<ContainerChildComponent> partes = new ArrayList<>();
        partes.add(TextDisplay.of("## Qual jogo você está jogando?\nSeus comandos vão responder sobre o jogo que você escolher."));
        partes.addAll(botoesDeJogos(jogos, null));
        return Container.of(partes);
    }

    Container jogoAtual(Jogo jogo, List<Jogo> jogos) {
        return telaDoJogo(jogo, jogos, "Você está em " + jogo.nome(), "Para trocar, escolha outro jogo.");
    }

    /** @param anterior null se for a primeira escolha da pessoa */
    Container trocouDeJogo(Jogo anterior, Jogo novo, List<Jogo> jogos) {
        String saiu = anterior == null || anterior.equals(novo) ? "" : "Você saiu de " + anterior.nome() + ". ";
        return telaDoJogo(
                novo, jogos, "Agora você está em " + novo.nome(), saiu + "A escolha vale em qualquer servidor.");
    }

    Container craft(Jogo jogo, Item item, int quantidade) {
        Craft craft = CalculadoraDeCraft.calcular(jogo, item.slug(), quantidade);
        List<ContainerChildComponent> partes = new ArrayList<>();

        if (craft.etapas().isEmpty()) {
            partes.add(titulo(jogo, item, "## " + item.nomePt() + "\nEste item não é fabricado, é coletado."));
            partes.add(Separator.createDivider(Separator.Spacing.SMALL));
            partes.add(TextDisplay.of("### Onde achar\n" + local(item)));
        } else {
            partes.add(titulo(jogo, item, "## " + quantidade + "x " + item.nomePt() + resumo(craft, quantidade)));
            partes.add(Separator.createDivider(Separator.Spacing.SMALL));
            partes.add(TextDisplay.of("### Pegue\n" + lista(jogo, craft.materiaPrima())));
            partes.addAll(bancadas(jogo, craft.etapas()));
            partes.add(ActionRow.of(
                    Button.primary(new Pedido(BOTAO_FALTA, jogo, item, quantidade).id(), "O que falta?"),
                    Button.secondary(new Pedido(BOTAO_ONDE_ACHAR, jogo, item, quantidade).id(), "Onde achar")));
        }
        return doJogo(jogo, partes);
    }

    Container item(Jogo jogo, Item item) {
        List<ContainerChildComponent> partes = new ArrayList<>();
        partes.add(titulo(jogo, item, "## " + item.nomePt() + "\n-# " + item.nome()));
        if (item.ondeAchar() != null || item.receitas().isEmpty()) {
            partes.add(TextDisplay.of("### Onde achar\n" + local(item)));
        }
        if (!item.receitas().isEmpty()) {
            partes.add(TextDisplay.of("### Como fazer\n" + receitas(jogo, item)));
        }

        List<Item> usos = jogo.usosDe(item);
        Item feito = item;
        // Um minério que só vira barra não diz muito: mostra também para que serve a barra.
        if (usos.size() == 1 && usos.getFirst().receitas().getFirst().ingredientes().size() == 1) {
            feito = usos.getFirst();
            partes.add(TextDisplay.of("### Vira " + icones.de(jogo, feito) + feito.nomePt() + "\n" + comoFazer(jogo, feito.receitas().getFirst())));
            usos = jogo.usosDe(feito);
        }
        if (!usos.isEmpty()) {
            partes.add(TextDisplay.of("### " + feito.nomePt() + " serve para\n" + usos(jogo, feito, usos)));
        }

        if (!feito.receitas().isEmpty()) {
            partes.add(ActionRow.of(Button.secondary(
                    new Pedido(BOTAO_CRAFT, jogo, feito, 1).id(), "Passo a passo: " + feito.nomePt())));
        }
        return doJogo(jogo, partes);
    }

    private static String receitas(Jogo jogo, Item item) {
        return item.receitas().stream().map(receita -> comoFazer(jogo, receita)).collect(Collectors.joining("\nou "));
    }

    private static String comoFazer(Jogo jogo, Receita receita) {
        String ingredientes = receita.ingredientes().entrySet().stream()
                .map(e -> e.getValue() + "x " + jogo.item(e.getKey()).nomePt())
                .collect(Collectors.joining(", "));
        return bancada(jogo, receita.bancada())
                + (receita.tempoSeg() == null ? "" : ", " + duracao(receita.tempoSeg()))
                + ": " + ingredientes
                + (receita.rende() == 1 ? "" : ". Rende " + receita.rende());
    }

    private String usos(Jogo jogo, Item ingrediente, List<Item> usos) {
        String lista = usos.stream()
                .limit(MAXIMO_DE_USOS)
                .map(uso -> "- " + icones.de(jogo, uso) + uso.nomePt() + ": **"
                        + uso.receitas().getFirst().ingredientes().get(ingrediente.slug()) + "**")
                .collect(Collectors.joining("\n"));
        int resto = usos.size() - MAXIMO_DE_USOS;
        return resto > 0 ? lista + "\n- e mais " + resto : lista;
    }

    Modal perguntarOQueTem(Pedido pedido) {
        var campo = TextInput.create(CAMPO_TENHO, TextInputStyle.PARAGRAPH)
                .setPlaceholder("10 madeiras, 3 barras de ferro")
                .setMaxLength(1000)
                .build();
        return Modal.create(pedido.id(), "O que falta?")
                .addComponents(Label.of("O que você já tem", "Separe por vírgulas. Vale só para esta conta.", campo))
                .build();
    }

    Container falta(Pedido pedido, String texto) {
        Jogo jogo = pedido.jogo();
        Craft completo = CalculadoraDeCraft.calcular(jogo, pedido.item().slug(), pedido.quantidade());
        var inventario = Inventario.ler(completo.itens(), texto);
        Craft falta = CalculadoraDeCraft.calcular(
                jogo, pedido.item().slug(), pedido.quantidade(), inventario.itens());

        String alvo = pedido.quantidade() + "x " + pedido.item().nomePt();
        String tem = inventario.itens().entrySet().stream()
                .map(e -> e.getValue() + "x " + jogo.item(e.getKey()).nomePt())
                .collect(Collectors.joining(", "));
        List<ContainerChildComponent> partes = new ArrayList<>();
        partes.add(TextDisplay.of("## O que falta para " + alvo + "\nVocê tem: " + (tem.isEmpty() ? "nada desta receita" : tem)));
        if (!inventario.ignorados().isEmpty()) {
            partes.add(TextDisplay.of("⚠️ Não achei nesta receita: " + String.join(", ", inventario.ignorados())
                    + ". Confira o nome, ou ignore se for de outra coisa."));
        }
        partes.add(Separator.createDivider(Separator.Spacing.SMALL));
        if (falta.etapas().isEmpty()) {
            partes.add(TextDisplay.of("Nada, você já tem o que queria."));
        } else {
            partes.add(TextDisplay.of(falta.materiaPrima().isEmpty()
                    ? "Você já tem todo o material. Agora é só fazer:"
                    : "### Pegue\n" + lista(jogo, falta.materiaPrima())));
            partes.addAll(bancadas(jogo, falta.etapas()));
        }
        partes.add(ActionRow.of(Button.secondary(pedido.id(), "Mudar o que eu tenho")));
        return doJogo(jogo, partes);
    }

    Container ondeAchar(Jogo jogo, Item item, int quantidade) {
        String locais = CalculadoraDeCraft.calcular(jogo, item.slug(), quantidade).materiaPrima().entrySet().stream()
                .map(e -> linha(jogo, e.getKey(), e.getValue()) + "\n" + local(e.getKey()))
                .collect(Collectors.joining("\n\n"));
        return doJogo(jogo, List.of(
                TextDisplay.of("## Onde achar\nPara " + quantidade + "x " + item.nomePt()), TextDisplay.of(locais)));
    }

    private Container telaDoJogo(Jogo jogo, List<Jogo> jogos, String titulo, String texto) {
        List<ContainerChildComponent> partes = new ArrayList<>();
        Imagens.placa(jogo).ifPresent(imagem -> partes.add(imagem(imagem, jogo.slug(), jogo.nome())));
        partes.add(TextDisplay.of("## " + titulo + "\n" + texto));
        partes.addAll(botoesDeJogos(jogos, jogo));
        List<ComandoDeJogo> proprios = comandosDe(jogo);
        if (!proprios.isEmpty()) {
            partes.add(TextDisplay.of("### Só neste jogo\n" + proprios.stream()
                    .map(comando -> "- " + atalhos.de(comando.nome()) + ": " + comando.descricao())
                    .collect(Collectors.joining("\n"))));
        }
        partes.add(ActionRow.of(Button.primary(BOTAO_AJUDA, "Como usar o bot")));
        return Container.of(partes).withAccentColor(Color.decode(jogo.cor()));
    }

    private static List<ActionRow> botoesDeJogos(List<Jogo> jogos, Jogo atual) {
        List<ActionRow> linhas = new ArrayList<>();
        for (int i = 0; i < jogos.size(); i += BOTOES_POR_LINHA) {
            linhas.add(ActionRow.of(jogos.subList(i, Math.min(i + BOTOES_POR_LINHA, jogos.size())).stream()
                    .map(jogo -> Button.secondary(BOTAO_JOGO + ":" + jogo.slug(), jogo.nome())
                            .withEmoji(Emoji.fromUnicode(jogo.emoji()))
                            .withDisabled(jogo.equals(atual)))
                    .toList()));
        }
        return linhas;
    }

    /** @param descricao lida por quem usa leitor de tela */
    static MediaGallery imagem(byte[] imagem, String nome, String descricao) {
        return MediaGallery.of(MediaGalleryItem.fromFile(FileUpload.fromData(imagem, nome + ".png"))
                .withDescription(descricao));
    }

    /** O título ganha a imagem do item ao lado, se ela existir. */
    static ContainerChildComponent titulo(Jogo jogo, Item item, String texto) {
        TextDisplay titulo = TextDisplay.of(texto);
        return Imagens.icone(jogo, item.slug())
                .<ContainerChildComponent>map(imagem -> Section.of(
                        Thumbnail.fromFile(FileUpload.fromData(imagem, item.slug() + ".png"))
                                .withDescription(item.nomePt()),
                        titulo))
                .orElse(titulo);
    }

    private static String resumo(Craft craft, int quantidade) {
        Etapa ultima = craft.etapas().getLast();
        List<String> avisos = new ArrayList<>();
        if (ultima.receita().desbloqueio() != null) {
            avisos.add("Desbloqueio: " + ultima.receita().desbloqueio() + ".");
        }
        if (ultima.produz() > quantidade) {
            avisos.add("A receita rende %d, então vai sobrar %d."
                    .formatted(ultima.receita().rende(), ultima.produz() - quantidade));
        }
        return avisos.isEmpty() ? "" : "\n" + String.join(" ", avisos);
    }

    /** Junta o que dá para fazer de uma vez na mesma bancada. */
    private List<TextDisplay> bancadas(Jogo jogo, List<Etapa> etapas) {
        record Parada(int nivel, String bancada) {}
        Map<Parada, List<Etapa>> paradas = etapas.stream()
                .collect(Collectors.groupingBy(
                        e -> new Parada(e.nivel(), e.receita().bancada()), LinkedHashMap::new, Collectors.toList()));

        List<TextDisplay> textos = new ArrayList<>();
        paradas.forEach((parada, daBancada) -> {
            String nome = bancada(jogo, parada.bancada());
            String itens = daBancada.stream().map(e -> etapa(jogo, e)).collect(Collectors.joining("\n"));
            textos.add(TextDisplay.of("### %d. %s%s\n%s".formatted(textos.size() + 1, nome, tempo(daBancada), itens)));
        });
        return textos;
    }

    private String etapa(Jogo jogo, Etapa etapa) {
        String linha = linha(jogo, etapa.item(), etapa.produz());
        if (etapa.receita().ingredientes().size() == 1) {
            return linha;
        }
        return linha + ", com " + etapa.receita().ingredientes().entrySet().stream()
                .map(e -> e.getValue() * etapa.fabricacoes() + "x " + jogo.item(e.getKey()).nomePt())
                .collect(Collectors.joining(", "));
    }

    /** Tempo somado usando uma bancada só, ou vazio se o de algum item não for conhecido. */
    private static String tempo(List<Etapa> etapas) {
        if (etapas.stream().anyMatch(e -> e.receita().tempoSeg() == null)) {
            return "";
        }
        return ", " + duracao(etapas.stream().mapToLong(e -> e.fabricacoes() * e.receita().tempoSeg()).sum());
    }

    /** No formato brasileiro: 8.061 ou 22,4. */
    static String numero(double valor) {
        return NumberFormat.getInstance(Locale.of("pt", "BR")).format(valor);
    }

    static String duracao(long total) {
        long horas = total / 3600;
        long minutos = total % 3600 / 60;
        long segundos = total % 60;
        return ((horas > 0 ? horas + " h " : "")
                        + (minutos > 0 ? minutos + " min " : "")
                        + (segundos > 0 ? segundos + " s" : ""))
                .strip();
    }

    private static String bancada(Jogo jogo, String slug) {
        return slug == null ? "Feito na mão" : jogo.item(slug).nomePt();
    }

    private String lista(Jogo jogo, Map<Item, Long> itens) {
        return itens.entrySet().stream()
                .map(e -> linha(jogo, e.getKey(), e.getValue()))
                .collect(Collectors.joining("\n"));
    }

    private String linha(Jogo jogo, Item item, long quantidade) {
        return icones.de(jogo, item) + "**" + quantidade + "x** " + item.nomePt();
    }

    private static String local(Item item) {
        return item.ondeAchar() == null ? "Ainda não temos essa informação." : item.ondeAchar();
    }

    private static Container doJogo(Jogo jogo, List<ContainerChildComponent> partes) {
        return doJogo(jogo, jogo.fontes(), partes);
    }

    /** Põe a cor do jogo e o rodapé com as fontes. */
    static Container doJogo(Jogo jogo, List<String> links, List<ContainerChildComponent> partes) {
        String fontes = links.stream()
                .map(fonte -> URI.create(fonte).getHost().replaceFirst("^www\\.", ""))
                .distinct()
                .collect(Collectors.joining(", "))
                .replaceFirst(", ([^,]+)$", " e $1");
        List<ContainerChildComponent> tudo = new ArrayList<>(partes);
        tudo.add(TextDisplay.of("-# %s %s, dados de %s. Troque com /jogo".formatted(jogo.emoji(), jogo.nome(), fontes)));
        return Container.of(tudo).withAccentColor(Color.decode(jogo.cor()));
    }
}
