package com.rocambor.backend.juego.partidaIndividual.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "estadistica_jugador")
@Data
@Getter
@Setter
public class estadisticaJugador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false, unique = true)
    private Long usuarioId;

    @Column(name = "partidas_jugadas", nullable = false)
    private Integer partidasJugadas = 0;

    @Column(name = "victorias", nullable = false)
    private Integer victorias = 0;

    @Column(name = "derrotas", nullable = false)
    private Integer derrotas = 0;

    @Column(name = "empates", nullable = false)
    private Integer empates = 0;

    @Column(name = "codillos", nullable = false)
    private Integer codillos = 0;

    @Column(name = "codillos_ganados", nullable = false)
    private Integer codillosGanados = 0;

    @Column(name = "puntos_totales", nullable = false)
    private Integer puntosTotales = 0;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @PrePersist
    public void prePersist() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }

}
