package io.github.igorpacheco1.gamechanger.guias;

import io.github.igorpacheco1.gamechanger.dados.Recursos;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Chefes, paredes e comidas do Core Keeper. */
public record GuiaCoreKeeper(
        List<String> fontesDosChefes,
        List<String> fontes,
        List<Chefe> chefes,
        List<Picareta> picaretas,
        List<Parede> paredes,
        List<Comida> comidas,
        List<Objetivo> objetivos) {

    private static final int SEGUNDOS_DA_VIDA_POR_SEGUNDO = 20;

    /**
     * @param distancia blocos até o Núcleo, ou null se o chefe não tiver ponto fixo ou ela for incerta
     * @param porSegmento a vida é de cada parte do corpo
     * @param invocacao o que chama o chefe de novo
     * @param itemDeInvocacao slug do item, ou null se ele não estiver no arquivo do jogo
     */
    public record Chefe(
            String slug,
            String nome,
            Vida vida,
            String lugar,
            Integer distancia,
            String distanciaIncerta,
            boolean porSegmento,
            List<String> tatica,
            String solta,
            Preparar preparar,
            String invocacao,
            String comoInvocar,
            String itemDeInvocacao) {}

    /** Vida para quem joga sozinho. Casual e difícil podem ser null. */
    public record Vida(Integer casual, int normal, Integer dificil) {}

    public record Preparar(String item, int quantidade) {}

    /** @param item slug, ou null se a picareta não estiver no arquivo do jogo */
    public record Picareta(String nome, String item, int dano) {}

    /** @param reducao dano que a parede ignora em cada golpe */
    public record Parede(String slug, String nome, int vida, int reducao, String aviso) {}

    public record Comida(String slug, String nome, int duracaoMin, Map<String, Double> efeitos) {}

    /** @param pratos pares de comidas */
    public record Objetivo(String slug, String nome, List<List<String>> pratos) {}

    public record Efeito(String tipo, double valor, int segundos) {}

    public static GuiaCoreKeeper ler() {
        return Recursos.lerJson("/guias/core-keeper.json", GuiaCoreKeeper.class);
    }

    public Comida comida(String slug) {
        return comidas.stream().filter(comida -> comida.slug().equals(slug)).findFirst().orElseThrow();
    }

    /** Golpes para quebrar a parede, ou vazio se ela ignorar todo o dano. */
    public static Optional<Integer> golpes(Parede parede, int dano) {
        return dano <= parede.reducao()
                ? Optional.empty()
                : Optional.of(Math.ceilDiv(parede.vida(), dano - parede.reducao()));
    }

    /** Picareta mais fraca que quebra a parede sem nenhum bônus. */
    public Optional<Picareta> primeiraQueQuebra(Parede parede) {
        return picaretas.stream()
                .sorted(Comparator.comparingInt(Picareta::dano))
                .filter(picareta -> golpes(parede, picareta.dano()).isPresent())
                .findFirst();
    }

    /** Efeitos do prato. Os iguais não somam, vale o maior. */
    public List<Efeito> efeitos(List<String> prato) {
        Map<String, Efeito> maiores = new LinkedHashMap<>();
        for (String slug : prato) {
            Comida comida = comida(slug);
            comida.efeitos().forEach((tipo, valor) -> {
                int segundos = tipo.equals("vida_por_seg") ? SEGUNDOS_DA_VIDA_POR_SEGUNDO : comida.duracaoMin() * 60;
                maiores.merge(tipo, new Efeito(tipo, valor, segundos), (a, b) -> b.valor() > a.valor() ? b : a);
            });
        }
        return new ArrayList<>(maiores.values());
    }
}
