package io.github.igorpacheco1.gamechanger.discord;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.igorpacheco1.gamechanger.crafting.Item;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import io.github.igorpacheco1.gamechanger.crafting.Receita;
import io.github.igorpacheco1.gamechanger.dados.LeitorDeJogos;
import io.github.igorpacheco1.gamechanger.dados.Recursos;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.dv8tion.jda.api.components.Component;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.container.Container;
import net.dv8tion.jda.api.components.mediagallery.MediaGallery;
import net.dv8tion.jda.api.components.section.Section;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;
import org.junit.jupiter.api.Test;

class MensagensTest {

    private static final Jogo ASTRONEER = LeitorDeJogos.ler("astroneer");
    private static final Jogo CORE_KEEPER = LeitorDeJogos.ler("core-keeper");
    private static final List<Jogo> JOGOS = List.of(ASTRONEER, CORE_KEEPER);

    private static final List<ComandoDeJogo> DO_JOGO = ComandoDeJogo.todos(JOGOS, new Icones());

    /** Jogo pequeno, para o teste não mudar quando os dados mudarem. */
    private static final Jogo MINI = new Jogo("mini", "Mini", "🎮", "#FFFFFF", "barra", List.of("https://exemplo.com/wiki"), List.of(
            new Item("minerio", "Ore", "Minério", "Nas paredes de pedra", List.of()),
            new Item("gosma", "Slime", "Gosma", null, List.of()),
            new Item("fornalha", "Furnace", "Fornalha", "Na base", List.of()),
            new Item("barra", "Bar", "Barra", null, List.of(receita("fornalha", 17, "minerio", 1))),
            new Item("bigorna", "Anvil", "Bigorna", null, List.of(
                    receita(null, null, "barra", 2, "gosma", 1), receita("fornalha", null, "barra", 3)))));

    private final Mensagens mensagens = new Mensagens(new Icones(), new Atalhos(), DO_JOGO);

    @Test
    void aTrocaMostraOsDoisJogosAImagemEACor() {
        var troca = mensagens.trocouDeJogo(ASTRONEER, CORE_KEEPER, JOGOS);

        assertTrue(texto(troca).contains("## Agora você está em Core Keeper\nVocê saiu de Astroneer."));
        assertEquals(0x2FA8A0, troca.getAccentColorRaw() & 0xFFFFFF);
        assertTrue(troca.getComponents().getFirst() instanceof MediaGallery);
    }

    @Test
    void aPrimeiraEscolhaNaoMostraJogoAnterior() {
        assertFalse(texto(mensagens.trocouDeJogo(null, ASTRONEER, JOGOS)).contains("saiu"));
    }

    @Test
    void oBotaoDoJogoAtualFicaDesativado() {
        var botoes = botoes(mensagens.jogoAtual(CORE_KEEPER, JOGOS)).subList(0, 2);

        assertEquals(List.of("jogo:astroneer", "jogo:core-keeper"), botoes.stream().map(Button::getCustomId).toList());
        assertEquals(List.of(false, true), botoes.stream().map(Button::isDisabled).toList());
    }

    @Test
    void craftMostraAsEtapasNaOrdemComOTempo() {
        assertEquals("""
                ## 2x Painel solar grande
                Desbloqueio: 4000 bytes.
                ### Pegue
                **2x** Laterita
                **2x** Quartzo
                **4x** Malaquita
                ### 1. Fornalha de fundição, 2 min
                **4x** Cobre
                **2x** Vidro
                **2x** Alumínio
                ### 2. Laboratório de química
                **2x** Liga de alumínio, com 2x Alumínio, 2x Cobre
                ### 3. Impressora média
                **2x** Painel solar grande, com 2x Liga de alumínio, 2x Vidro, 2x Cobre
                -# 🚀 Astroneer, dados de astroneer.wiki.gg e astroneer.fandom.com. Troque com /jogo""",
                texto(craft(ASTRONEER, "large-solar-panel", 2)));
    }

    @Test
    void craftSeparaAsBancadasDoMesmoNivel() {
        String texto = texto(craft(CORE_KEEPER, "iron-pickaxe", 1));

        assertTrue(texto.contains("Fornalha, 1 min 8 s\n**4x** Barra de ferro"), texto);
        assertTrue(texto.contains("Forno de fundição, 22 s\n**1x** Barra de ouro"), texto);
    }

    @Test
    void craftAvisaQuandoSobra() {
        assertTrue(texto(craft(CORE_KEEPER, "wood-floor", 3)).contains("A receita rende 2, então vai sobrar 1."));
    }

    @Test
    void materiaPrimaMostraOndeAchar() {
        assertTrue(texto(craft(ASTRONEER, "resin", 1)).contains("### Onde achar\nTodos os planetas"));
    }

    @Test
    void ondeAcharListaTodaAMateriaPrima() {
        String texto = texto(mensagens.ondeAchar(MINI, MINI.item("bigorna"), 1));

        assertTrue(texto.contains("**2x** Minério\nNas paredes de pedra"), texto);
        assertTrue(texto.contains("**1x** Gosma\nAinda não temos essa informação."), texto);
    }

    @Test
    void ajudaDeQuemNaoEscolheuComecaPelosJogos() {
        var ajuda = mensagens.ajuda(JOGOS, null);

        assertTrue(texto(ajuda).contains("Primeiro, escolha o jogo"));
        assertEquals(List.of("jogo:astroneer", "jogo:core-keeper"), botoes(ajuda).subList(0, 2).stream().map(Button::getCustomId).toList());
    }

    @Test
    void ajudaEnsinaTodosOsComandosComExemploDoJogo() {
        String ajuda = texto(mensagens.ajuda(JOGOS, CORE_KEEPER));
        var doCoreKeeper = DO_JOGO.stream().filter(comando -> comando.jogo().equals(CORE_KEEPER)).toList();

        assertFalse(ajuda.contains("/planeta"), ajuda);
        for (var comando : Comandos.definicoes(doCoreKeeper)) {
            assertTrue(comando.getName().equals("ajuda") || ajuda.contains("### /" + comando.getName()), ajuda);
        }
        assertTrue(ajuda.contains("`/craft item: Picareta de ferro`"), ajuda);
    }

    @Test
    void itemMostraOndeAcharNoQueViraEParaQueServe() {
        assertEquals("""
                ## Minério
                -# Ore
                ### Onde achar
                Nas paredes de pedra
                ### Vira Barra
                Fornalha, 17 s: 1x Minério
                ### Barra serve para
                - Bigorna: **2**
                -# 🎮 Mini, dados de exemplo.com. Troque com /jogo""",
                texto(mensagens.item(MINI, MINI.item("minerio"))));
    }

    @Test
    void itemMostraTodasAsReceitas() {
        String texto = texto(mensagens.item(MINI, MINI.item("bigorna")));

        assertTrue(texto.contains("### Como fazer\nFeito na mão: 2x Barra, 1x Gosma\nou Fornalha: 3x Barra"), texto);
    }

    @Test
    void faltaDescontaOQueAPessoaTem() {
        String falta = texto(mensagens.falta(picareta(), "10 madeiras, 3 barras de ferro, 2 peixes"));

        assertTrue(falta.contains("Você tem: 10x Madeira, 3x Barra de ferro"), falta);
        assertTrue(falta.contains("Não achei nesta receita: 2 peixes"), falta);
        assertTrue(falta.contains("### Pegue\n**1x** Minério de ferro\n**1x** Minério de ouro\n"), falta);
    }

    @Test
    void faltaAvisaQuandoSoPrecisaMontar() {
        String falta = texto(mensagens.falta(picareta(), "4 madeiras, 4 barras de ferro, 1 barra de ouro"));

        assertTrue(falta.contains("Você já tem todo o material."), falta);
        assertFalse(falta.contains("Fornalha"), falta);
    }

    private static Pedido picareta() {
        return new Pedido(Mensagens.BOTAO_FALTA, CORE_KEEPER, CORE_KEEPER.item("iron-pickaxe"), 1);
    }

    @Test
    void todaMensagemCabeNosLimitesDoDiscord() {
        for (Jogo jogo : LeitorDeJogos.lerTodos()) {
            conferir(mensagens.trocouDeJogo(null, jogo, JOGOS));
            conferir(mensagens.ajuda(JOGOS, jogo));
            for (var item : jogo.itens()) {
                // 50 é o tamanho aproximado de um ícone no texto.
                assertTrue(texto(craft(jogo, item.slug(), 1000)).length() + 50 * 30 <= 4000);
                conferir(craft(jogo, item.slug(), 1000));
                conferir(mensagens.ondeAchar(jogo, item, 1000));
                conferir(mensagens.item(jogo, item));
                var pedido = new Pedido(Mensagens.BOTAO_FALTA, jogo, item, 1000);
                conferir(mensagens.falta(pedido, "x".repeat(1000)));
                assertEquals(pedido.id(), mensagens.perguntarOQueTem(pedido).getId());
            }
        }
    }

    @Test
    void osNomesDosIconesSaoAceitosPeloDiscord() {
        for (Jogo jogo : LeitorDeJogos.lerTodos()) {
            var icones = Recursos.listar("/imagens/icones/" + jogo.slug(), ".png");
            assertFalse(icones.isEmpty());
            for (String slug : icones) {
                assertTrue(Icones.nome(jogo, slug).matches("\\w{2,32}"), Icones.nome(jogo, slug));
            }
        }
    }

    @Test
    void todoComandoProprioCabeNosLimitesETemImagem() {
        for (var comando : DO_JOGO) {
            assertTrue(comando.comSlug(comando.exemplo()).isPresent(), comando.nome());
            for (var opcao : comando.opcoes()) {
                var resposta = comando.responder(opcao, 1000);
                conferir(resposta);
                // 50 é o tamanho aproximado de um ícone no texto.
                assertTrue(texto(resposta).length() + 50 * 30 <= 4000, opcao.nome());
                conferir(mensagens.outroJogo(comando, opcao, 1000, null));
                boolean semImagem = List.of("troca", "cozinhar").contains(comando.nome())
                        || opcao.slug().equals("aeoluz") && comando.nome().equals("energia");
                assertEquals(!semImagem, resposta.getComponents().getFirst() instanceof MediaGallery, opcao.nome());
            }
        }
    }

    @Test
    void comandoDeOutroJogoOfereceTrocar() {
        var chefe = DO_JOGO.stream().filter(c -> c.nome().equals("chefe")).findFirst().orElseThrow();
        var resposta = mensagens.outroJogo(chefe, chefe.comSlug("ghorm").orElseThrow(), 1, ASTRONEER);

        assertTrue(texto(resposta).contains("## /chefe é do Core Keeper\nSeu jogo ativo é Astroneer."));
        assertEquals(List.of("trocar:chefe:ghorm:1", "ficar"), botoes(resposta).stream().map(Button::getCustomId).toList());
    }

    @Test
    void aTelaDoJogoMostraSoOsComandosDele() {
        String tela = texto(mensagens.jogoAtual(ASTRONEER, JOGOS));

        assertTrue(tela.contains("### Só neste jogo\n- /planeta: "), tela);
        assertFalse(tela.contains("/chefe"), tela);
    }

    @Test
    void trocaMostraOPrecoEASobra() {
        String troca = responder("troca", "quartz", 5);

        assertTrue(troca.startsWith("## 5x Quartzo: 3 sucatas\nNa Plataforma de troca.\nA troca entrega 6, então vai sobrar 1."), troca);
    }

    @Test
    void minerarAvisaQueAContaNaoTemBonus() {
        assertTrue(responder("minerar", "stone", 1).contains("cai de 11 para 9"));
        assertTrue(responder("minerar", "fossil", 1).contains("Nenhuma picareta quebra sem bônus."));
        assertTrue(responder("minerar", "fossil", 1).contains("só o dano da picareta"));
    }

    private static String responder(String nome, String opcao, int quantidade) {
        var comando = DO_JOGO.stream().filter(c -> c.nome().equals(nome)).findFirst().orElseThrow();
        return texto(comando.responder(comando.comSlug(opcao).orElseThrow(), quantidade));
    }

    private static Receita receita(String bancada, Integer tempoSeg, Object... ingredientes) {
        Map<String, Integer> quantidades = new LinkedHashMap<>();
        for (int i = 0; i < ingredientes.length; i += 2) {
            quantidades.put((String) ingredientes[i], (Integer) ingredientes[i + 1]);
        }
        return new Receita(bancada, 1, tempoSeg, null, quantidades);
    }

    /** A própria JDA recusa uma mensagem com componentes ou texto demais. */
    private static void conferir(Container mensagem) {
        new MessageCreateBuilder().useComponentsV2().setComponents(mensagem).build().close();
    }

    private Container craft(Jogo jogo, String slug, int quantidade) {
        return mensagens.craft(jogo, jogo.item(slug), quantidade);
    }

    private static List<Button> botoes(Container mensagem) {
        return mensagem.getComponents().stream()
                .filter(ActionRow.class::isInstance)
                .flatMap(linha -> ((ActionRow) linha).getButtons().stream())
                .toList();
    }

    private static String texto(Container mensagem) {
        return mensagem.getComponents().stream()
                .map(MensagensTest::texto)
                .filter(texto -> !texto.isEmpty())
                .collect(Collectors.joining("\n"));
    }

    private static String texto(Component parte) {
        return switch (parte) {
            case TextDisplay texto -> texto.getContent();
            case Section secao -> secao.getContentComponents().stream()
                    .map(MensagensTest::texto)
                    .collect(Collectors.joining("\n"));
            default -> "";
        };
    }
}
