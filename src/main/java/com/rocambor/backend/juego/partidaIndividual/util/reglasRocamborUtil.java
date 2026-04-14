package com.rocambor.backend.juego.partidaIndividual.util;

import com.rocambor.backend.juego.partidaIndividual.dto.cartaDTO;

import java.util.ArrayList;
import java.util.List;

public class reglasRocamborUtil {

    public static boolean isSpecialTrump(cartaDTO card) {
        return card.getRank() == 1 && ("espadas".equals(card.getSuit()) || "bastos".equals(card.getSuit()));
    }

    public static boolean isTrump(cartaDTO card, String trump) {
        return trump != null && (trump.equals(card.getSuit()) || isSpecialTrump(card));
    }

    public static boolean isMala(cartaDTO card, String trump) {
        if (!card.getSuit().equals(trump)) return false;
        if (("espadas".equals(trump) || "bastos".equals(trump)) && card.getRank() == 2) return true;
        return ("oros".equals(trump) || "copas".equals(trump)) && card.getRank() == 7;
    }

    public static int rankScore(cartaDTO card) {
        List<Integer> longOrder = List.of(12,11,10,7,6,5,4,3,2);
        List<Integer> roundOrder = List.of(12,11,10,1,2,3,4,5,6,7);
        List<Integer> order = ("espadas".equals(card.getSuit()) || "bastos".equals(card.getSuit())) ? longOrder : roundOrder;
        int idx = order.indexOf(card.getRank());
        return idx == -1 ? 999 : idx;
    }

    public static List<cartaDTO> legalCardsForHand(List<cartaDTO> cards, String leadSuit, String trump, cartaDTO leadCard) {
        if (leadSuit == null) return new ArrayList<>(cards);

        if (leadCard != null && isTrump(leadCard, trump)) {
            List<cartaDTO> trumpCards = cards.stream().filter(c -> isTrump(c, trump)).toList();
            return trumpCards.isEmpty() ? new ArrayList<>(cards) : new ArrayList<>(trumpCards);
        }

        List<cartaDTO> follow = cards.stream()
                .filter(c -> c.getSuit().equals(leadSuit) && !isSpecialTrump(c))
                .toList();

        return follow.isEmpty() ? new ArrayList<>(cards) : new ArrayList<>(follow);
    }

    public static int trumpRank(cartaDTO card, String trump) {
        if (card.getRank() == 1 && "espadas".equals(card.getSuit())) return 1000;

        if (card.getSuit().equals(trump)) {
            if (("espadas".equals(trump) || "bastos".equals(trump)) && card.getRank() == 2) return 900;
            if (("oros".equals(trump) || "copas".equals(trump)) && card.getRank() == 7) return 900;
        }

        if (card.getRank() == 1 && "bastos".equals(card.getSuit())) return 800;

        if (("oros".equals(trump) || "copas".equals(trump))
                && card.getRank() == 1
                && card.getSuit().equals(trump)) {
            return 700;
        }

        if (card.getSuit().equals(trump)) return 500 - rankScore(card);

        return 0;
    }

    public static int trickValue(cartaDTO card, String leadSuit, String trump) {
        if (isTrump(card, trump)) return 1000 + trumpRank(card, trump);
        if (card.getSuit().equals(leadSuit)) return 500 - rankScore(card);
        return -rankScore(card);
    }

    public static int compareTrickCards(cartaDTO a, cartaDTO b, String leadSuit, String trump) {
        return trickValue(a, leadSuit, trump) - trickValue(b, leadSuit, trump);
    }

    public static int nextSeat(int activeIndex) {
        return (activeIndex + 1) % 3;
    }

    public static int activeIndexForSeat(List<Integer> seatMap, int seat) {
        return seatMap.indexOf(seat);
    }

    public static int humanActiveIndex(List<Integer> seatMap) {
        return activeIndexForSeat(seatMap, 0);
    }
    
}
