package com.rocambor.backend.juego.partidaIndividual;

import com.rocambor.backend.juego.partidaIndividual.dto.cartaDTO;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class jugadaDTO {

    private int seat;
    private cartaDTO card;

    public jugadaDTO() {
    }

    public jugadaDTO(int seat, cartaDTO card) {
        this.seat = seat;
        this.card = card;
    }

}
