package com.rocambor.backend.juego.partidaIndividual.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class jugadorMesaDTO {

    private int seat;
    private String nombre;
    private String rol; // PLAYER o DEALER
    private boolean humano;
    private boolean activo;

}
