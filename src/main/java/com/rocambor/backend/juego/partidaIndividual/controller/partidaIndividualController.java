package com.rocambor.backend.juego.partidaIndividual.controller;

import com.rocambor.backend.juego.partidaIndividual.dto.crearPartidaRequestDTO;
import com.rocambor.backend.juego.partidaIndividual.dto.jugarCartaRequestDTO;
import com.rocambor.backend.juego.partidaIndividual.service.partidaIndividualService;
import com.rocambor.backend.usuarios.registrarUsuario.dto.ApiResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/juego/partida-individual")
public class partidaIndividualController {

    private final partidaIndividualService partidaIndividualService;

    public partidaIndividualController(partidaIndividualService partidaIndividualService) {
        this.partidaIndividualService = partidaIndividualService;
    }

    @PostMapping("/crear")
    public ResponseEntity<ApiResponseDTO> crear(@Valid @RequestBody crearPartidaRequestDTO request) {
        return ResponseEntity.ok(partidaIndividualService.crearPartida(request));
    }

    @GetMapping("/{partidaId}")
    public ResponseEntity<ApiResponseDTO> obtenerEstado(@PathVariable Long partidaId) {
        return ResponseEntity.ok(partidaIndividualService.obtenerEstado(partidaId));
    }

    @PostMapping("/jugar-carta")
    public ResponseEntity<ApiResponseDTO> jugarCarta(@Valid @RequestBody jugarCartaRequestDTO request) {
        return ResponseEntity.ok(partidaIndividualService.jugarCarta(request));
    }

    @PostMapping("/{partidaId}/siguiente-trick")
    public ResponseEntity<ApiResponseDTO> siguienteTrick(@PathVariable Long partidaId) {
        return ResponseEntity.ok(partidaIndividualService.siguienteTrick(partidaId));
    }

}
