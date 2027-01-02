package io.github.igorpacheco1.gamechanger.discord;

import io.github.igorpacheco1.gamechanger.crafting.Item;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import java.util.List;
import java.util.Optional;

/** O que um botão pede. Vai inteiro no id do botão, então ele funciona mesmo depois de o bot reiniciar. */
record Pedido(String acao, Jogo jogo, Item item, int quantidade) {

    String id() {
        return String.join(":", acao, jogo.slug(), item.slug(), String.valueOf(quantidade));
    }

    /** Vazio se o botão for de uma versão antiga, com um jogo ou item que não existe mais. */
    static Optional<Pedido> ler(String id, List<Jogo> jogos) {
        String[] partes = id.split(":");
        if (partes.length != 4) {
            return Optional.empty();
        }
        return jogos.stream()
                .filter(jogo -> jogo.slug().equals(partes[1]))
                .flatMap(jogo -> jogo.itens().stream()
                        .filter(item -> item.slug().equals(partes[2]))
                        .map(item -> new Pedido(partes[0], jogo, item, Integer.parseInt(partes[3]))))
                .findFirst();
    }
}
