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

    @Test
    void registraOsComandos() {
        assertEquals(
                List.of("ajuda", "jogo", "craft", "item"),
                Comandos.definicoes().stream().map(SlashCommandData::getName).toList());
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

    private static String slug(String texto) {
        return Comandos.encontrar(CORE_KEEPER, texto).map(Item::slug).orElse("");
    }
}
