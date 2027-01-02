package io.github.igorpacheco1.gamechanger.crafting;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class BuscaDeItensTest {

    private static final Jogo JOGO = new Jogo("teste", "Teste", "🎮", "#FFFFFF", null, List.of(), List.of(
            new Item("tin-ore", "Tin Ore", "Minério de estanho", null, List.of()),
            new Item("tin-bar", "Tin Bar", "Barra de estanho", null, List.of()),
            new Item("tin-anvil", "Tin Anvil", "Bigorna de estanho", null, List.of()),
            new Item("raw-tin", "Raw Tin", "Estanho bruto", null, List.of())));

    @Test
    void ignoraAcentosEMaiusculas() {
        assertEquals(List.of("tin-ore"), buscar("MINERIO"));
    }

    @Test
    void procuraTambemEmIngles() {
        assertEquals(List.of("tin-anvil"), buscar("anvil"));
    }

    @Test
    void mostraPrimeiroOsQueComecamComOTexto() {
        // "Estanho bruto" começa com o texto; os outros só contêm, e seguem em ordem alfabética.
        assertEquals(List.of("raw-tin", "tin-bar", "tin-anvil", "tin-ore"), buscar("estanho"));
    }

    @Test
    void oNomeIgualVemPrimeiro() {
        Jogo jogo = new Jogo("teste", "Teste", "🎮", "#FFFFFF", null, List.of(), List.of(
                new Item("boat-workbench", "Boat Workbench", "Bancada de barcos", null, List.of()),
                new Item("boat", "Boat", "Barco", null, List.of())));

        assertEquals("boat", BuscaDeItens.buscar(jogo, "boat").getFirst().slug());
    }

    private static List<String> buscar(String texto) {
        return BuscaDeItens.buscar(JOGO, texto).stream().map(Item::slug).toList();
    }
}
