package io.github.igorpacheco1.gamechanger.discord;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.igorpacheco1.gamechanger.crafting.Item;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import io.github.igorpacheco1.gamechanger.dados.LeitorDeJogos;
import java.util.List;
import net.dv8tion.jda.api.interactions.commands.Command.Choice;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;
import org.junit.jupiter.api.Test;

class ComandosTest {

    private static final Jogo CORE_KEEPER = LeitorDeJogos.ler("core-keeper");
    private static final List<ComandoDeJogo> DO_JOGO =
            ComandoDeJogo.todos(List.of(LeitorDeJogos.ler("astroneer"), CORE_KEEPER), new Icones());

    @Test
    void registraOsComandos() {
        assertEquals(
                List.of("ajuda", "jogo", "craft", "item", "planeta", "energia", "troca", "chefe", "minerar", "cozinhar"),
                Comandos.definicoes(DO_JOGO).stream().map(SlashCommandData::getName).toList());
    }

    @Test
    void sugereSoItensQueTemReceita() {
        var sugestoes = Comandos.sugestoes(CORE_KEEPER, "ferro", true).stream().map(Choice::getName).toList();

        assertTrue(sugestoes.contains("Picareta de ferro"));
        assertFalse(sugestoes.contains("Minério de ferro"));
    }

    @Test
    void oItemSugereTambemMateriaPrima() {
        var sugestoes = Comandos.sugestoes(CORE_KEEPER, "ferro", false).stream().map(Choice::getName).toList();

        assertTrue(sugestoes.contains("Minério de ferro"));
    }

    @Test
    void botaoAntigoNaoQuebra() {
        var jogos = List.of(CORE_KEEPER);

        assertTrue(Pedido.ler("craft:core-keeper:iron-pickaxe:2", jogos).isPresent());
        assertTrue(Pedido.ler("craft:core-keeper:nao-existe:2", jogos).isEmpty());
        assertTrue(Pedido.ler("craft", jogos).isEmpty());
    }

    @Test
    void respeitaOLimiteDeSugestoes() {
        assertTrue(Comandos.sugestoes(CORE_KEEPER, "", false).size() <= 25);
    }

    @Test
    void encontraPeloSlugOuPeloNome() {
        assertEquals("iron-pickaxe", slug("iron-pickaxe"));
        assertEquals("iron-pickaxe", slug("picareta de ferro"));
        assertEquals("", slug("não existe"));
        assertEquals("", slug(" "));
    }

    @Test
    void comandoProprioEncontraPeloSlugPeloNomeESemAcento() {
        assertEquals("ra-akar", opcao("chefe", "ra-akar"));
        assertEquals("glurch", opcao("chefe", "glurch"));
        assertEquals("lava-rock", opcao("minerar", "ROCHA"));
        assertEquals("lithium", opcao("troca", "litio"));
        assertEquals("", opcao("chefe", " "));
        assertEquals("", opcao("chefe", "não existe"));
    }

    @Test
    void botaoDeComandoProprioLevaAOpcaoEAQuantidade() {
        var consulta = Comandos.Consulta.ler("ver:troca:lithium:5", DO_JOGO).orElseThrow();

        assertEquals("troca", consulta.comando().nome());
        assertEquals("lithium", consulta.opcao().slug());
        assertEquals(5, consulta.quantidade());
        assertTrue(Comandos.Consulta.ler("ver:troca:nao-existe:5", DO_JOGO).isEmpty());
        assertTrue(Comandos.Consulta.ler("ver:antigo:lithium:5", DO_JOGO).isEmpty());
        assertTrue(Comandos.Consulta.ler("", DO_JOGO).isEmpty());
    }

    private static String opcao(String comando, String texto) {
        return DO_JOGO.stream().filter(c -> c.nome().equals(comando)).findFirst().orElseThrow()
                .encontrar(texto).map(ComandoDeJogo.Opcao::slug).orElse("");
    }

    private static String slug(String texto) {
        return Comandos.encontrar(CORE_KEEPER, texto).map(Item::slug).orElse("");
    }
}
