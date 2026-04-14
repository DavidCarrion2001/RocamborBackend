package com.rocambor.backend.juego.partidaIndividual.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class jugarCartaRequestDTO {

    @NotNull(message = "El partidaId es obligatorio")
    private Long partidaId;

    @NotNull(message = "El usuarioId es obligatorio")
    private Long usuarioId;

    @Valid
    @NotNull(message = "La carta es obligatoria")
    private cartaDTO carta;

}
