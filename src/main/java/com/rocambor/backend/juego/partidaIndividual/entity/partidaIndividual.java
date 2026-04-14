package com.rocambor.backend.juego.partidaIndividual.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "partida_individual")
@Data
@Getter
@Setter
public class partidaIndividual {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "estado_partida", nullable = false)
    private String estadoPartida;

    @Column(name = "modo_juego", nullable = false)
    private String modoJuego;

    @Column(name = "dealer_seat")
    private Integer dealerSeat;

    @Column(name = "trump")
    private String trump;

    @Column(name = "turno_actual")
    private Integer turnoActual;

    @Column(name = "trick_number")
    private Integer trickNumber;

    @Column(name = "man_seat")
    private Integer manSeat;

    @Column(name = "finalizada")
    private Boolean finalizada;

    @Column(name = "ganador_seat")
    private Integer ganadorSeat;

    @Column(name = "resultado")
    private String resultado;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.fechaCreacion = now;
        this.fechaActualizacion = now;

        if (this.finalizada == null) {
            this.finalizada = false;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }

}
