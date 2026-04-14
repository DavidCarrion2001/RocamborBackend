package com.rocambor.backend.juego.partidaIndividual.repository;

import com.rocambor.backend.juego.partidaIndividual.entity.estadisticaJugador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface estadisticaJugadorRepo extends JpaRepository<estadisticaJugador, Long> {

    Optional<estadisticaJugador> findByUsuarioId(Long usuarioId);

}
