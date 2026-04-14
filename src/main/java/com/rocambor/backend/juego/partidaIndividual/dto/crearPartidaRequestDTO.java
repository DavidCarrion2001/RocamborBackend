package com.rocambor.backend.juego.partidaIndividual.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class crearPartidaRequestDTO {

    @NotNull(message = "El usuarioId es obligatorio")
    private Long usuarioId;

    private String modoJuego = "SOLO";


}
