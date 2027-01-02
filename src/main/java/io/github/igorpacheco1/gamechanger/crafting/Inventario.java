package io.github.igorpacheco1.gamechanger.crafting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * O que a pessoa escreveu que já tem, como "10 madeiras, 3 barras de ferro".
 *
 * @param itens slug e quantidade
 * @param ignorados trechos que não batem com nenhum item esperado
 */
public record Inventario(Map<String, Long> itens, List<String> ignorados) {

    private static final Pattern QUANTIDADE_ANTES = Pattern.compile("(\\d{1,9})\\s*x?\\s+(.+)|(\\d{1,9})x(.+)");
    private static final Pattern QUANTIDADE_DEPOIS = Pattern.compile("(.+?)\\s*[:x]?\\s*(\\d{1,9})");
    private static final Set<String> LIGACOES = Set.of("de", "do", "da", "of");

    /** @param esperados itens da receita; o resto do jogo não muda a conta */
    public static Inventario ler(List<Item> esperados, String texto) {
        Map<String, Long> itens = new LinkedHashMap<>();
        List<String> ignorados = new ArrayList<>();
        for (String trecho : texto.split("[,;\\n]")) {
            String limpo = trecho.strip();
            if (limpo.isEmpty()) {
                continue;
            }
            String nome = limpo;
            long quantidade = 1;
            Matcher antes = QUANTIDADE_ANTES.matcher(limpo);
            Matcher depois = QUANTIDADE_DEPOIS.matcher(limpo);
            if (antes.matches()) {
                quantidade = Long.parseLong(antes.group(1) != null ? antes.group(1) : antes.group(3));
                nome = antes.group(2) != null ? antes.group(2) : antes.group(4);
            } else if (depois.matches()) {
                nome = depois.group(1);
                quantidade = Long.parseLong(depois.group(2));
            }
            Optional<Item> item = encontrar(esperados, nome);
            if (item.isPresent()) {
                itens.merge(item.get().slug(), quantidade, Long::sum);
            } else {
                ignorados.add(limpo);
            }
        }
        return new Inventario(itens, ignorados);
    }

    /** Nome igual, ou parte do nome se só um item servir: "ferro" pode ser minério ou barra. */
    private static Optional<Item> encontrar(List<Item> esperados, String nome) {
        List<String> procurado = palavras(nome);
        for (Item item : esperados) {
            if (palavras(item.nomePt()).equals(procurado) || palavras(item.nome()).equals(procurado)) {
                return Optional.of(item);
            }
        }
        List<Item> parecidos = esperados.stream()
                .filter(item -> palavras(item.nomePt()).containsAll(procurado)
                        || palavras(item.nome()).containsAll(procurado))
                .toList();
        return parecidos.size() == 1 && !procurado.isEmpty() ? Optional.of(parecidos.getFirst()) : Optional.empty();
    }

    private static List<String> palavras(String nome) {
        return Arrays.stream(BuscaDeItens.normalizar(nome).split("[^a-z0-9]+"))
                .filter(palavra -> !palavra.isEmpty() && !LIGACOES.contains(palavra))
                .map(Inventario::singular)
                .collect(Collectors.toList());
    }

    /** Aproximado, mas basta: a mesma regra vale para o que a pessoa escreve e para o nome do item. */
    private static String singular(String palavra) {
        return palavra.replaceFirst("oes$", "ao")
                .replaceFirst("([aeou])is$", "$1l")
                .replaceFirst("ns$", "m")
                .replaceFirst("([rz])es$", "$1")
                .replaceFirst("s$", "");
    }
}
