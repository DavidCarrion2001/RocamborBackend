package com.rocambor.backend.juego.partidaIndividual.util;

import com.rocambor.backend.juego.partidaIndividual.dto.cartaDTO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class barajaUtil {

    private static final List<String> SUITS = List.of("oros", "copas", "espadas", "bastos");
    private static final List<Integer> RANKS = List.of(1,2,3,4,5,6,7,10,11,12);

    public static List<cartaDTO> crearBaraja() {
        List<cartaDTO> deck = new ArrayList<>();
        for (String suit : SUITS) {
            for (Integer rank : RANKS) {
                deck.add(new cartaDTO(rank, suit));
            }
        }
        return deck;
    }

    public static void mezclar(List<cartaDTO> deck) {
        Collections.shuffle(deck);
    }

}
