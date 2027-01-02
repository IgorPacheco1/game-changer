package io.github.igorpacheco1.gamechanger.crafting;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class InventarioTest {

    private static final List<Item> RECEITA = List.of(
            new Item("wood", "Wood", "Madeira", null, List.of()),
            new Item("iron-ore", "Iron Ore", "Minério de ferro", null, List.of()),
            new Item("iron-bar", "Iron Bar", "Barra de ferro", null, List.of()),
            new Item("metal", "Scrap Metal", "Metal velho", null, List.of()));

    @Test
    void entendePluralAcentoEOrdem() {
        assertEquals(
                Map.of("wood", 10L, "iron-bar", 3L, "iron-ore", 2L, "metal", 4L),
                ler("10 madeiras, 3 Barras de Ferro\nminerios de ferro: 2; 4x metais velhos").itens());
    }

    @Test
    void entendeInglesESomaRepetidos() {
        assertEquals(Map.of("iron-bar", 5L), ler("2x iron bar, 3 iron bars").itens());
    }

    @Test
    void semNumeroValeUm() {
        assertEquals(Map.of("wood", 1L), ler("madeira").itens());
    }

    @Test
    void parteDoNomeSoValeSeNaoHouverDuvida() {
        assertEquals(Map.of("iron-bar", 3L), ler("3 barras").itens());

        var ambiguo = ler("3 ferro, 2 pedras");
        assertEquals(Map.of(), ambiguo.itens());
        assertEquals(List.of("3 ferro", "2 pedras"), ambiguo.ignorados());
    }

    @Test
    void textoVazioNaoTemNada() {
        assertEquals(new Inventario(Map.of(), List.of()), ler(" , \n"));
    }

    private static Inventario ler(String texto) {
        return Inventario.ler(RECEITA, texto);
    }
}
