package com.rocambor.backend.juego.partidaIndividual.dto;

public class cartaDTO {

    private int rank;
    private String suit;

    public cartaDTO() {
    }

    public cartaDTO(int rank, String suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public String getSuit() {
        return suit;
    }

    public void setSuit(String suit) {
        this.suit = suit;
    }

}
