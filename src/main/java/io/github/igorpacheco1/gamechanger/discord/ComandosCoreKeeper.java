package io.github.igorpacheco1.gamechanger.discord;

import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import io.github.igorpacheco1.gamechanger.discord.ComandoDeJogo.Opcao;
import io.github.igorpacheco1.gamechanger.guias.GuiaCoreKeeper;
import io.github.igorpacheco1.gamechanger.guias.GuiaCoreKeeper.Chefe;
import io.github.igorpacheco1.gamechanger.guias.GuiaCoreKeeper.Comida;
import io.github.igorpacheco1.gamechanger.guias.GuiaCoreKeeper.Efeito;
import io.github.igorpacheco1.gamechanger.guias.GuiaCoreKeeper.Objetivo;
import io.github.igorpacheco1.gamechanger.guias.GuiaCoreKeeper.Parede;
import io.github.igorpacheco1.gamechanger.guias.GuiaCoreKeeper.Picareta;
import io.github.igorpacheco1.gamechanger.guias.GuiaCoreKeeper.Vida;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;

/** {@code /chefe}, {@code /minerar} e {@code /cozinhar}. */
final class ComandosCoreKeeper {

    /** Comida que aumenta o dano de mineração. */
    private static final String COMIDA_DE_MINERAR = "orange-cave-guppy";

    private static final Map<String, String> EFEITOS = Map.ofEntries(
            Map.entry("vida_por_seg", "+%s de vida por segundo"),
            Map.entry("vida_maxima", "+%s de vida máxima"),
            Map.entry("vida_por_golpe", "+%s de vida por golpe"),
            Map.entry("velocidade_pct", "+%s%% de velocidade"),
            Map.entry("velocidade_corpo_a_corpo_pct", "+%s%% de velocidade de ataque de perto"),
            Map.entry("velocidade_distancia_pct", "+%s%% de velocidade de ataque de longe"),
            Map.entry("dano_corpo_a_corpo_pct", "+%s%% de dano de perto"),
            Map.entry("dano_distancia_pct", "+%s%% de dano de longe"),
            Map.entry("dano_magico_pct", "+%s%% de dano mágico"),
            Map.entry("dano_mineracao", "+%s de dano ao minerar"),
            Map.entry("barreira_magica", "+%s de barreira mágica"),
            Map.entry("mana_por_seg", "+%s de mana por segundo"),
            Map.entry("brilho", "+%s de luz"),
            Map.entry("brilho_azul", "+%s de luz azul"));

    private final Jogo jogo;
    private final Icones icones;
    private final GuiaCoreKeeper guia = GuiaCoreKeeper.ler();
    private final List<Opcao> chefes;
    private final List<Opcao> paredes;
    private final List<Opcao> objetivos;

    ComandosCoreKeeper(Jogo jogo, Icones icones) {
        this.jogo = jogo;
        this.icones = icones;
        chefes = guia.chefes().stream().map(c -> new Opcao(c.slug(), c.nome())).toList();
        paredes = guia.paredes().stream().map(p -> new Opcao(p.slug(), p.nome())).toList();
        objetivos = guia.objetivos().stream().map(o -> new Opcao(o.slug(), o.nome())).toList();
    }

    List<ComandoDeJogo> todos() {
        return List.of(
                new ComandoDeJogo(jogo, "chefe", "Mostra onde fica um chefe, a vida e como vencer",
                        "chefe", false, "ghorm", chefes, (slug, quantidade) -> chefe(slug)),
                new ComandoDeJogo(jogo, "minerar", "Mostra qual picareta quebra uma parede e em quantos golpes",
                        "parede", false, "stone", paredes, (slug, quantidade) -> minerar(slug)),
                new ComandoDeJogo(jogo, "cozinhar", "Mostra os pratos para lutar, minerar ou explorar",
                        "objetivo", false, "corpo-a-corpo", objetivos, (slug, quantidade) -> cozinhar(slug)));
    }

    private Container chefe(String slug) {
        Chefe chefe = guia.chefes().stream().filter(c -> c.slug().equals(slug)).findFirst().orElseThrow();
        List<ContainerChildComponent> partes = new ArrayList<>();
        Imagens.guia("chefe", slug).ifPresent(imagem -> partes.add(Mensagens.imagem(imagem, slug, chefe.nome())));
        String distancia = chefe.distancia() != null
                ? " A " + Mensagens.numero(chefe.distancia()) + " blocos do Núcleo."
                : chefe.distanciaIncerta() != null ? " " + chefe.distanciaIncerta() + "." : "";
        partes.add(TextDisplay.of("## " + chefe.nome() + "\n" + chefe.lugar() + "." + distancia));
        partes.add(Separator.createDivider(Separator.Spacing.SMALL));
        partes.add(TextDisplay.of("### Vida jogando sozinho\n" + vida(chefe.vida())
                + (chefe.porSegmento() ? ", em cada segmento" : "")
                + "\nCada jogador a mais aumenta a vida."));
        if (!chefe.tatica().isEmpty()) {
            partes.add(TextDisplay.of("### Como vencer\n- " + String.join("\n- ", chefe.tatica())));
        }
        if (chefe.solta() != null) {
            partes.add(TextDisplay.of("### Sempre solta\n" + chefe.solta() + "."));
        }
        partes.add(TextDisplay.of("### Para invocar\n" + chefe.invocacao() + "."
                + (chefe.comoInvocar() == null ? "" : " " + chefe.comoInvocar())));

        List<Button> botoes = new ArrayList<>();
        botoes.add(ComandoDeJogo.botao("cozinhar", "corpo-a-corpo", "Comida para a luta"));
        if (chefe.preparar() != null) {
            var item = jogo.item(chefe.preparar().item());
            botoes.add(Button.secondary(
                    new Pedido(Mensagens.BOTAO_CRAFT, jogo, item, chefe.preparar().quantidade()).id(),
                    "Fabricar " + chefe.preparar().quantidade() + "x " + item.nomePt()));
        }
        if (chefe.itemDeInvocacao() != null) {
            var item = jogo.item(chefe.itemDeInvocacao());
            botoes.add(Button.secondary(
                    new Pedido(Mensagens.BOTAO_CRAFT, jogo, item, 1).id(), "Fabricar " + item.nomePt()));
        }
        partes.add(ActionRow.of(botoes));
        partes.add(ComandoDeJogo.lista("chefe", "Ver outro chefe", chefes, slug, 1));
        return Mensagens.doJogo(jogo, guia.fontesDosChefes(), partes);
    }

    private static String vida(Vida vida) {
        List<String> modos = new ArrayList<>();
        if (vida.casual() != null) {
            modos.add("Casual **" + Mensagens.numero(vida.casual()) + "**");
        }
        modos.add("Normal **" + Mensagens.numero(vida.normal()) + "**");
        if (vida.dificil() != null) {
            modos.add("Difícil **" + Mensagens.numero(vida.dificil()) + "**");
        }
        return String.join(", ", modos);
    }

    private Container minerar(String slug) {
        Parede parede = guia.paredes().stream().filter(p -> p.slug().equals(slug)).findFirst().orElseThrow();
        Optional<Picareta> primeira = guia.primeiraQueQuebra(parede);
        List<ContainerChildComponent> partes = new ArrayList<>();
        Imagens.guia("minerar", slug).ifPresent(imagem -> partes.add(Mensagens.imagem(
                imagem, slug, "Golpes de cada picareta em: " + parede.nome())));
        partes.add(TextDisplay.of("## " + parede.nome() + "\n"
                + primeira.map(p -> "Quebra a partir de: **" + p.nome() + "**.")
                        .orElse("Nenhuma picareta quebra sem bônus.")
                + " A parede ignora os primeiros " + Mensagens.numero(parede.reducao()) + " de dano de cada golpe."
                + (parede.aviso() == null ? "" : "\n" + parede.aviso())));
        partes.add(Separator.createDivider(Separator.Spacing.SMALL));
        if (primeira.isPresent()) {
            partes.add(TextDisplay.of("### Golpes para quebrar\n" + guia.picaretas().stream()
                    .filter(p -> GuiaCoreKeeper.golpes(parede, p.dano()).isPresent())
                    .map(p -> "- " + (p.item() == null ? "" : icones.de(jogo, p.item())) + p.nome() + ": **"
                            + GuiaCoreKeeper.golpes(parede, p.dano()).get() + "**")
                    .collect(Collectors.joining("\n"))));
        } else {
            Picareta melhor = guia.picaretas().getLast();
            partes.add(TextDisplay.of("### O que falta\nA melhor picareta, " + melhor.nome() + ", dá " + melhor.dano()
                    + " de dano. Você precisa passar de " + Mensagens.numero(parede.reducao())
                    + ", somando equipamento e comida."));
        }
        partes.add(TextDisplay.of((primeira.isPresent() ? "### Para ir mais rápido\n" : "### Dicas\n") + dicaDeComida(parede, primeira)
                + "\n- Não pare no meio: a parede se recupera depois de 5 segundos."));
        partes.add(TextDisplay.of("-# A conta usa só o dano da picareta. Equipamento e comida aumentam o dano."));

        List<Button> botoes = new ArrayList<>();
        primeira.filter(p -> p.item() != null && !jogo.item(p.item()).receitas().isEmpty())
                .ifPresent(p -> botoes.add(Button.secondary(
                        new Pedido(Mensagens.BOTAO_CRAFT, jogo, jogo.item(p.item()), 1).id(), "Fabricar " + p.nome())));
        botoes.add(ComandoDeJogo.botao("cozinhar", "minerar", "Comida para minerar"));
        partes.add(ActionRow.of(botoes));
        partes.add(ComandoDeJogo.lista("minerar", "Ver outra parede", paredes, slug, 1));
        return Mensagens.doJogo(jogo, guia.fontes(), partes);
    }

    private String dicaDeComida(Parede parede, Optional<Picareta> primeira) {
        Comida comida = guia.comida(COMIDA_DE_MINERAR);
        int bonus = comida.efeitos().get("dano_mineracao").intValue();
        String dica = "- " + icones.de(jogo, comida.slug()) + "Um prato com " + comida.nome() + " dá +" + bonus + " de dano.";
        if (primeira.isEmpty()) {
            return dica;
        }
        int sem = GuiaCoreKeeper.golpes(parede, primeira.get().dano()).get();
        int com = GuiaCoreKeeper.golpes(parede, primeira.get().dano() + bonus).get();
        return com < sem
                ? dica + " Com a " + primeira.get().nome() + ", cai de " + sem + " para " + com + "."
                : dica;
    }

    private Container cozinhar(String slug) {
        Objetivo objetivo = guia.objetivos().stream().filter(o -> o.slug().equals(slug)).findFirst().orElseThrow();
        List<ContainerChildComponent> partes = new ArrayList<>();
        partes.add(Mensagens.titulo(jogo, jogo.item("cooking-pot"), "## Pratos para " + objetivo.nome().toLowerCase()
                + "\nJunte os dois na panela. A ordem não importa e fica pronto em 10 segundos."));
        partes.add(Separator.createDivider(Separator.Spacing.SMALL));
        for (List<String> prato : objetivo.pratos()) {
            String nomes = prato.stream()
                    .map(guia::comida)
                    .map(comida -> icones.de(jogo, comida.slug()) + comida.nome())
                    .collect(Collectors.joining(" + "));
            partes.add(TextDisplay.of("### " + nomes + "\n" + efeitos(guia.efeitos(prato))));
        }
        partes.add(TextDisplay.of("-# Dois ingredientes com o mesmo efeito não somam, vale o maior."));
        partes.add(ComandoDeJogo.lista("cozinhar", "Escolher outro objetivo", objetivos, slug, 1));
        return Mensagens.doJogo(jogo, guia.fontes(), partes);
    }

    /** Uma linha para cada duração, da maior para a menor. */
    private static String efeitos(List<Efeito> efeitos) {
        Map<Integer, List<String>> porDuracao = new LinkedHashMap<>();
        efeitos.stream()
                .sorted((a, b) -> b.segundos() - a.segundos())
                .forEach(e -> porDuracao.computeIfAbsent(e.segundos(), s -> new ArrayList<>())
                        .add(EFEITOS.get(e.tipo()).formatted(Mensagens.numero(e.valor()))));
        return porDuracao.entrySet().stream()
                .map(e -> "- " + Mensagens.duracao(e.getKey()) + ": " + String.join(", ", e.getValue()))
                .collect(Collectors.joining("\n"));
    }
}
