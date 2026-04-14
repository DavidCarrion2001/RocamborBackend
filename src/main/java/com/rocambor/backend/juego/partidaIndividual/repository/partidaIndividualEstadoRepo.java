package com.rocambor.backend.juego.partidaIndividual.repository;

import com.rocambor.backend.juego.partidaIndividual.entity.partidaIndividualEstado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface partidaIndividualEstadoRepo extends JpaRepository<partidaIndividualEstado, Long> {

    Optional<partidaIndividualEstado> findByPartidaId(Long partidaId);

}
