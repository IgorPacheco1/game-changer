package io.github.igorpacheco1.gamechanger.discord;

import io.github.igorpacheco1.gamechanger.crafting.Item;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import io.github.igorpacheco1.gamechanger.discord.ComandoDeJogo.Opcao;
import io.github.igorpacheco1.gamechanger.guias.GuiaAstroneer;
import io.github.igorpacheco1.gamechanger.guias.GuiaAstroneer.Conta;
import io.github.igorpacheco1.gamechanger.guias.GuiaAstroneer.Painel;
import io.github.igorpacheco1.gamechanger.guias.GuiaAstroneer.Planeta;
import io.github.igorpacheco1.gamechanger.guias.GuiaAstroneer.Troca;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.container.ContainerChildComponent;
import net.dv8tion.jda.api.components.separator.Separator;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;

/** {@code /planeta}, {@code /energia} e {@code /troca}. */
final class ComandosAstroneer {

    private static final List<String> FORCA = List.of("muito baixo", "baixo", "médio", "alto", "muito alto");
    private static final String PAINEL_MEDIO = "medium-solar-panel";
    private static final String TURBINA_MEDIA = "medium-wind-turbine";
    /** Um recurso que há em mais planetas que isso é fácil de achar, não precisa de atalho. */
    private static final int MAXIMO_DE_PLANETAS = 4;

    private final Jogo jogo;
    private final Icones icones;
    private final GuiaAstroneer guia = GuiaAstroneer.ler();
    private final List<Opcao> planetas;
    private final List<Opcao> recursos;

    ComandosAstroneer(Jogo jogo, Icones icones) {
        this.jogo = jogo;
        this.icones = icones;
        planetas = guia.planetas().stream().map(p -> new Opcao(p.slug(), p.nome())).toList();
        recursos = guia.trocas().stream()
                .flatMap(troca -> troca.itens().stream())
                .map(slug -> new Opcao(slug, nome(slug)))
                .sorted(Comparator.comparing(Opcao::nome))
                .toList();
    }

    List<ComandoDeJogo> todos() {
        return List.of(
                new ComandoDeJogo(jogo, "planeta", "Mostra o que há em um planeta e como ligar o núcleo",
                        "planeta", false, "glacio", planetas, (slug, quantidade) -> planeta(guia.planeta(slug))),
                new ComandoDeJogo(jogo, "energia", "Mostra se vale usar sol ou vento em um planeta",
                        "planeta", false, "glacio", planetas, (slug, quantidade) -> energia(guia.planeta(slug))),
                new ComandoDeJogo(jogo, "troca", "Mostra quantas sucatas custa um recurso",
                        "recurso", true, "lithium", recursos, this::troca));
    }

    private Container planeta(Planeta planeta) {
        List<ContainerChildComponent> partes = new ArrayList<>();
        Imagens.guia("planeta", planeta.slug()).ifPresent(imagem -> partes.add(Mensagens.imagem(
                imagem, planeta.slug(), planeta.nome())));
        partes.add(TextDisplay.of("## %s\n%s, %s. Sol %s e vento %s.%s".formatted(
                planeta.nome(), planeta.tipo(), planeta.dificuldade(), planeta.sol(), planeta.vento(),
                planeta.dlc() == null ? "" : " Precisa da DLC " + planeta.dlc() + ".")));
        partes.add(Separator.createDivider(Separator.Spacing.SMALL));
        partes.add(TextDisplay.of(nucleo(planeta)));
        partes.add(TextDisplay.of("### O que aproveitar\n" + recursos(planeta) + "\n**No ar**: " + gases(planeta)));
        if (planeta.cuidado() != null) {
            partes.add(TextDisplay.of("### Cuidado\n" + planeta.cuidado()));
        }

        List<Button> botoes = new ArrayList<>();
        botoes.add(ComandoDeJogo.botao("energia", planeta.slug(), "Energia em " + planeta.nome()));
        if (planeta.materialDoMotor() != null && !jogo.item(planeta.materialDoMotor()).receitas().isEmpty()) {
            botoes.add(fabricar(jogo.item(planeta.materialDoMotor())));
        }
        partes.add(ActionRow.of(botoes));
        partes.add(ComandoDeJogo.lista("planeta", "Ver outro planeta", planetas, planeta.slug(), 1));
        return responder(partes);
    }

    private String nucleo(Planeta planeta) {
        if (planeta.materialDoMotor() == null) {
            return "### Energia das câmaras\nCada câmara pede " + planeta.camara() + " U/s.";
        }
        Item material = jogo.item(planeta.materialDoMotor());
        String faltam = guia.gasesQueFaltam(jogo, planeta).stream()
                .map(gas -> gas.nomePt().toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(" e "));
        return """
                ### Para ligar o núcleo
                1. Leve %s**1x** %s.%s
                2. Ligue uma câmara: ela pede %d U/s por 30 segundos. Uma opção: %s.
                3. Desça pela câmara e ponha o material no motor. Ele revela o Tríptico Geométrico, que liga o motor no lado oposto."""
                .formatted(
                        icones.de(jogo, material), material.nomePt(),
                        faltam.isEmpty() ? "" : " Não tem " + faltam + " no ar daqui, então leve pronto.",
                        planeta.camara(), planeta.camaraDica());
    }

    private String recursos(Planeta planeta) {
        if (planeta.recursos().isEmpty()) {
            return "Sem minérios. O que vale aqui são os gases.";
        }
        return planeta.recursos().entrySet().stream()
                .map(camada -> "**" + camada.getKey() + "**: " + camada.getValue().stream()
                        .map(slug -> icones.de(jogo, slug) + nome(slug))
                        .collect(Collectors.joining(", ")))
                .collect(Collectors.joining("\n"));
    }

    private String gases(Planeta planeta) {
        return planeta.gases().isEmpty()
                ? "nenhum gás"
                : planeta.gases().entrySet().stream()
                        .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                        .map(gas -> icones.de(jogo, gas.getKey()) + nome(gas.getKey()) + " " + gas.getValue() + " PPU")
                        .collect(Collectors.joining(", "));
    }

    private Container energia(Planeta planeta) {
        List<ContainerChildComponent> partes = new ArrayList<>();
        Imagens.guia("energia", planeta.slug()).ifPresent(imagem -> partes.add(Mensagens.imagem(
                imagem, planeta.slug(), "Quanto um painel solar médio rende em cada planeta")));
        int diferenca = FORCA.indexOf(planeta.vento()) - FORCA.indexOf(planeta.sol());
        boolean conhecido = planeta.multiplicadorSolar() != null;
        String titulo = !conhecido || diferenca == 0
                ? planeta.nome() + ": sol e vento"
                : "Em " + planeta.nome() + ", use " + (diferenca > 0 ? "vento" : "sol");
        partes.add(TextDisplay.of("## " + titulo + "\nSol " + planeta.sol() + " e vento " + planeta.vento() + "."));
        partes.add(Separator.createDivider(Separator.Spacing.SMALL));

        String camara = "### Para ligar uma câmara (" + planeta.camara() + " U/s)";
        camara += planeta.camaraDica() == null
                ? "\nAinda não temos uma sugestão para este planeta."
                : "\n- " + planeta.camaraDica();
        if (conhecido) {
            partes.add(TextDisplay.of("### Quanto cada painel rende com sol\n" + guia.paineis().stream()
                    .map(painel -> "- " + nome(painel.item()) + ": **"
                            + Mensagens.numero(painel.rende() * planeta.multiplicadorSolar()) + " U/s**")
                    .collect(Collectors.joining("\n"))));
            Painel medio = guia.paineis().stream().filter(p -> p.item().equals(PAINEL_MEDIO)).findFirst().orElseThrow();
            int quantos = GuiaAstroneer.paineisPara(planeta, medio);
            camara += "\n- ou " + quantos + (quantos == 1 ? " painel solar médio" : " painéis solares médios")
                    + ", enquanto tiver sol";
        } else {
            partes.add(TextDisplay.of("Ainda não temos quanto um painel solar rende aqui."));
        }
        partes.add(TextDisplay.of(camara));
        partes.add(ActionRow.of(
                ComandoDeJogo.botao("planeta", planeta.slug(), "Abrir " + planeta.nome()),
                fabricar(jogo.item(diferenca > 0 && conhecido ? TURBINA_MEDIA : PAINEL_MEDIO))));
        partes.add(ComandoDeJogo.lista("energia", "Comparar com outro planeta", planetas, planeta.slug(), 1));
        return responder(partes);
    }

    private Container troca(String slug, int quantidade) {
        Item item = jogo.item(slug);
        Conta conta = guia.sucatasPara(slug, quantidade);
        String sobra = conta.recebe() > quantidade
                ? "\nA troca entrega " + conta.recebe() + ", então vai sobrar " + (conta.recebe() - quantidade) + "."
                : "";
        List<ContainerChildComponent> partes = new ArrayList<>();
        partes.add(Mensagens.titulo(jogo, item, "## %dx %s: %s\nNa Plataforma de troca.%s".formatted(
                quantidade, item.nomePt(), sucatas(conta.sucatas()), sobra)));

        List<Planeta> onde = guia.ondeTem(slug);
        boolean raro = !onde.isEmpty() && onde.size() <= MAXIMO_DE_PLANETAS;
        if (raro) {
            partes.add(TextDisplay.of("Se preferir buscar, tem em "
                    + onde.stream().map(Planeta::nome).collect(Collectors.joining(", ")) + "."));
        }
        partes.add(Separator.createDivider(Separator.Spacing.SMALL));
        partes.add(TextDisplay.of("### O que a sucata compra\n" + guia.trocas().stream()
                .map(this::tabela)
                .collect(Collectors.joining("\n"))));
        if (raro) {
            partes.add(ActionRow.of(onde.stream()
                    .map(p -> ComandoDeJogo.botao("planeta", p.slug(), "Abrir " + p.nome()))
                    .toList()));
        }
        partes.add(ComandoDeJogo.lista("troca", "Ver outro recurso", recursos, slug, quantidade));
        return responder(partes);
    }

    private String tabela(Troca troca) {
        return "- **" + sucatas(troca.sucata()) + "** por " + troca.recebe() + ": "
                + troca.itens().stream().map(s -> icones.de(jogo, s) + nome(s)).collect(Collectors.joining(", "));
    }

    private static String sucatas(int quantas) {
        return quantas == 1 ? "1 sucata" : quantas + " sucatas";
    }

    private Button fabricar(Item item) {
        return Button.secondary(new Pedido(Mensagens.BOTAO_CRAFT, jogo, item, 1).id(), "Fabricar " + item.nomePt());
    }

    private String nome(String slug) {
        return jogo.item(slug).nomePt();
    }

    private Container responder(List<ContainerChildComponent> partes) {
        return Mensagens.doJogo(jogo, guia.fontes(), partes);
    }
}
