package io.github.igorpacheco1.gamechanger.guias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.igorpacheco1.gamechanger.guias.GuiaCoreKeeper.Efeito;
import io.github.igorpacheco1.gamechanger.guias.GuiaCoreKeeper.Parede;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class GuiaCoreKeeperTest {

    private static final GuiaCoreKeeper GUIA = GuiaCoreKeeper.ler();
    private static final Parede PEDRA = new Parede("pedra", "Pedra", 300, 55, null);

    @Test
    void contaOsGolpesDescontandoAReducao() {
        assertEquals(Optional.of(11), GuiaCoreKeeper.golpes(PEDRA, 83));
        assertEquals(Optional.of(3), GuiaCoreKeeper.golpes(PEDRA, 167));
        assertEquals(Optional.empty(), GuiaCoreKeeper.golpes(PEDRA, 55));
    }

    @Test
    void achaAPicaretaMaisFracaQueQuebra() {
        assertEquals("Picareta de estanho", GUIA.primeiraQueQuebra(PEDRA).orElseThrow().nome());
        assertTrue(GUIA.primeiraQueQuebra(new Parede("dura", "Dura", 100, 5000, null)).isEmpty());
    }

    @Test
    void efeitosIguaisNaoSomam() {
        assertEquals(
                List.of(
                        new Efeito("dano_corpo_a_corpo_pct", 22.4, 600),
                        new Efeito("vida_por_seg", 5.4, 20),
                        new Efeito("velocidade_corpo_a_corpo_pct", 9.2, 600)),
                GUIA.efeitos(List.of("pinegrapple", "pink-palace-fish")));
    }
}
