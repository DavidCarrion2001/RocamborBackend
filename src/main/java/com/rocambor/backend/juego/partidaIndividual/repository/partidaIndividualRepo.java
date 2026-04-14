package com.rocambor.backend.juego.partidaIndividual.repository;

import com.rocambor.backend.juego.partidaIndividual.entity.partidaIndividual;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface partidaIndividualRepo extends JpaRepository<partidaIndividual, Long> {

    List<partidaIndividual> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);

}
