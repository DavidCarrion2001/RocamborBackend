package com.rocambor.backend.juego.partidaIndividual;

import com.rocambor.backend.juego.partidaIndividual.dto.cartaDTO;
import com.rocambor.backend.juego.partidaIndividual.dto.jugadorMesaDTO;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Data
@Getter
@Setter
public class estadoJuego {

    private int dealer;
    private List<Integer> seatMap = new ArrayList<>();
    private int manSeat;
    private String trump;
    private String playMode;
    private int leader;
    private int currentPlayer;
    private int trickNumber;
    private boolean waitingNext;
    private boolean finished;
    private Integer lastWinner;
    private List<List<cartaDTO>> hands = new ArrayList<>();
    private List<cartaDTO> reserve = new ArrayList<>();
    private List<jugadaDTO> currentTrick = new ArrayList<>();
    private List<Integer> scores = new ArrayList<>();

    private int humanSeat;
    private List<jugadorMesaDTO> players;
    private String playerMessage;

}
