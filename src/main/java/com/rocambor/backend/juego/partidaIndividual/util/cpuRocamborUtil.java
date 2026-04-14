package com.rocambor.backend.juego.partidaIndividual.util;

import com.rocambor.backend.juego.partidaIndividual.dto.cartaDTO;

import java.util.Comparator;
import java.util.List;

public class cpuRocamborUtil {

    public static cartaDTO chooseAiCard(List<cartaDTO> cards, String leadSuit, String trump, cartaDTO leadCard) {
        List<cartaDTO> legal = reglasRocamborUtil.legalCardsForHand(cards, leadSuit, trump, leadCard);
        return legal.stream()
                .sorted(Comparator.comparingInt(reglasRocamborUtil::rankScore).reversed())
                .findFirst()
                .orElse(null);
    }
    
}
