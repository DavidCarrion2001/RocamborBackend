package com.rocambor.backend.juego.partidaIndividual.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Setter
@Getter
public class partidaEstadoResponseDTO {

    private Long partidaId;
    private String estadoPartida;
    private boolean finalizada;
    private String resultado;
    private String estadoJson;

}
