package com.rocambor.backend.juego.partidaIndividual.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rocambor.backend.juego.partidaIndividual.dto.cartaDTO;
import com.rocambor.backend.juego.partidaIndividual.dto.crearPartidaRequestDTO;
import com.rocambor.backend.juego.partidaIndividual.dto.jugarCartaRequestDTO;
import com.rocambor.backend.juego.partidaIndividual.dto.partidaEstadoResponseDTO;
import com.rocambor.backend.juego.partidaIndividual.entity.estadisticaJugador;
import com.rocambor.backend.juego.partidaIndividual.entity.partidaIndividual;
import com.rocambor.backend.juego.partidaIndividual.entity.partidaIndividualEstado;
import com.rocambor.backend.juego.partidaIndividual.estadoJuego;
import com.rocambor.backend.juego.partidaIndividual.jugadaDTO;
import com.rocambor.backend.juego.partidaIndividual.repository.estadisticaJugadorRepo;
import com.rocambor.backend.juego.partidaIndividual.repository.partidaIndividualEstadoRepo;
import com.rocambor.backend.juego.partidaIndividual.repository.partidaIndividualRepo;
import com.rocambor.backend.juego.partidaIndividual.util.barajaUtil;
import com.rocambor.backend.juego.partidaIndividual.util.cpuRocamborUtil;
import com.rocambor.backend.juego.partidaIndividual.util.reglasRocamborUtil;
import com.rocambor.backend.usuarios.registrarUsuario.dto.ApiResponseDTO;
import com.rocambor.backend.usuarios.registrarUsuario.usuarioRepository.usuarioRepo;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class partidaIndividualService {

    private final partidaIndividualRepo partidaRepository;
    private final partidaIndividualEstadoRepo estadoRepository;
    private final estadisticaJugadorRepo estadisticaRepository;
    private final usuarioRepo usuarioRepo;
    private final ObjectMapper objectMapper;

    public partidaIndividualService(
            partidaIndividualRepo partidaRepository,
            partidaIndividualEstadoRepo estadoRepository,
            estadisticaJugadorRepo estadisticaRepository,
            usuarioRepo usuarioRepo,
            ObjectMapper objectMapper
    ) {
        this.partidaRepository = partidaRepository;
        this.estadoRepository = estadoRepository;
        this.estadisticaRepository = estadisticaRepository;
        this.usuarioRepo = usuarioRepo;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ApiResponseDTO crearPartida(crearPartidaRequestDTO request) {
        if (request.getUsuarioId() == null || !usuarioRepo.existsById(request.getUsuarioId().intValue())) {
            return new ApiResponseDTO(false, "El usuario no existe", null);
        }

        List<cartaDTO> deck = barajaUtil.crearBaraja();
        barajaUtil.mezclar(deck);

        int dealer = new Random().nextInt(4);
        List<Integer> seatMap = new ArrayList<>(List.of(0, 1, 2, 3));
        seatMap.remove(Integer.valueOf(dealer));
        boolean humanIsDealer = dealer == 0;

        List<List<cartaDTO>> hands = new ArrayList<>();
        hands.add(new ArrayList<>(deck.subList(0, 9)));
        hands.add(new ArrayList<>(deck.subList(9, 18)));
        hands.add(new ArrayList<>(deck.subList(18, 27)));

        List<cartaDTO> reserve = new ArrayList<>(deck.subList(27, deck.size()));

        String trump = List.of("oros", "copas", "espadas", "bastos")
                .get(new Random().nextInt(4));

        int manSeat = 0;
        int leaderSeat = (dealer + 1) % 4;
        int leaderIndex = seatMap.indexOf(leaderSeat);

        estadoJuego estadoJuego = new estadoJuego();
        estadoJuego.setDealer(dealer);
        estadoJuego.setSeatMap(seatMap);
        estadoJuego.setManSeat(manSeat);
        estadoJuego.setTrump(trump);
        estadoJuego.setPlayMode("solo");
        estadoJuego.setLeader(leaderIndex);
        estadoJuego.setCurrentPlayer(leaderIndex);
        estadoJuego.setTrickNumber(1);
        estadoJuego.setWaitingNext(false);
        estadoJuego.setFinished(false);
        estadoJuego.setLastWinner(null);
        estadoJuego.setHands(hands);
        estadoJuego.setReserve(reserve);
        estadoJuego.setCurrentTrick(new ArrayList<>());
        estadoJuego.setScores(new ArrayList<>(List.of(0, 0, 0)));
        estadoJuego.setHumanSeat(0);
        estadoJuego.setPlayerMessage(humanIsDealer ? "Eres repartidor en esta ronda" : "Eres jugador en esta ronda");

        partidaIndividual partida = new partidaIndividual();
        partida.setUsuarioId(request.getUsuarioId());
        partida.setEstadoPartida("EN_CURSO");
        partida.setModoJuego("SOLO");
        partida.setDealerSeat(dealer);
        partida.setTrump(trump);
        partida.setTurnoActual(leaderIndex);
        partida.setTrickNumber(1);
        partida.setManSeat(manSeat);
        partida.setFinalizada(false);
        partidaRepository.save(partida);

        int humanIdx = reglasRocamborUtil.humanActiveIndex(estadoJuego.getSeatMap());

        if (humanIdx == -1) {
            autoResolverPartidaSiHumanoEsDealer(estadoJuego, partida);
        } else if (estadoJuego.getCurrentPlayer() != humanIdx) {
            autoPlay(estadoJuego, partida);
        }

        partidaIndividualEstado estado = new partidaIndividualEstado();
        estado.setPartidaId(partida.getId());
        estado.setEstadoJson(toJson(estadoJuego));
        estadoRepository.save(estado);

        return new ApiResponseDTO(true, "Partida creada correctamente", buildResponse(partida, estado.getEstadoJson()));
    }

    @Transactional(readOnly = true)
    public ApiResponseDTO obtenerEstado(Long partidaId) {
        partidaIndividual partida = partidaRepository.findById(partidaId).orElse(null);
        if (partida == null) {
            return new ApiResponseDTO(false, "La partida no existe", null);
        }

        partidaIndividualEstado estado = estadoRepository.findByPartidaId(partidaId).orElse(null);
        if (estado == null) {
            return new ApiResponseDTO(false, "No se encontró el estado de la partida", null);
        }

        return new ApiResponseDTO(true, "Estado obtenido correctamente", buildResponse(partida, estado.getEstadoJson()));
    }

    @Transactional
    public ApiResponseDTO jugarCarta(jugarCartaRequestDTO request) {
        partidaIndividual partida = partidaRepository.findById(request.getPartidaId()).orElse(null);
        if (partida == null) {
            return new ApiResponseDTO(false, "La partida no existe", null);
        }

        if (Boolean.TRUE.equals(partida.getFinalizada())) {
            return new ApiResponseDTO(false, "La partida ya está finalizada", null);
        }

        if (!partida.getUsuarioId().equals(request.getUsuarioId())) {
            return new ApiResponseDTO(false, "La partida no pertenece al usuario", null);
        }

        partidaIndividualEstado estadoEntity = estadoRepository.findByPartidaId(request.getPartidaId()).orElse(null);
        if (estadoEntity == null) {
            return new ApiResponseDTO(false, "No se encontró el estado de la partida", null);
        }

        estadoJuego estado = fromJson(estadoEntity.getEstadoJson());

        int humanIdx = reglasRocamborUtil.humanActiveIndex(estado.getSeatMap());
        if (humanIdx == -1) {
            return new ApiResponseDTO(false, "El jugador es dealer en esta ronda", null);
        }

        if (estado.getCurrentPlayer() != humanIdx) {
            return new ApiResponseDTO(false, "Aún no es turno del jugador", null);
        }

        if (estado.isWaitingNext()) {
            return new ApiResponseDTO(false, "Debes avanzar a la siguiente baza", null);
        }

        cartaDTO leadCard = estado.getCurrentTrick().isEmpty() ? null : estado.getCurrentTrick().get(0).getCard();
        String leadSuit = null;
        if (leadCard != null) {
            leadSuit = (leadCard.getRank() == 1 && "bastos".equals(leadCard.getSuit()))
                    ? "bastos"
                    : leadCard.getSuit();
        }

        List<cartaDTO> legal = reglasRocamborUtil.legalCardsForHand(
                estado.getHands().get(humanIdx),
                leadSuit,
                estado.getTrump(),
                leadCard
        );

        boolean cartaPermitida = legal.stream().anyMatch(c ->
                c.getRank() == request.getCarta().getRank()
                        && c.getSuit().equals(request.getCarta().getSuit())
        );

        if (!cartaPermitida) {
            return new ApiResponseDTO(false, "La carta no es válida para esta jugada", null);
        }

        removeCard(estado.getHands().get(humanIdx), request.getCarta());
        estado.getCurrentTrick().add(new jugadaDTO(humanIdx, request.getCarta()));

        if (estado.getCurrentTrick().size() == 3) {
            finishTrick(estado, partida);
        } else {
            estado.setCurrentPlayer(reglasRocamborUtil.nextSeat(humanIdx));
            autoPlay(estado, partida);
        }

        estadoEntity.setEstadoJson(toJson(estado));
        estadoRepository.save(estadoEntity);
        partidaRepository.save(partida);

        return new ApiResponseDTO(true, "Jugada realizada correctamente", buildResponse(partida, estadoEntity.getEstadoJson()));
    }

    @Transactional
    public ApiResponseDTO siguienteTrick(Long partidaId) {
        partidaIndividual partida = partidaRepository.findById(partidaId).orElse(null);
        if (partida == null) {
            return new ApiResponseDTO(false, "La partida no existe", null);
        }

        partidaIndividualEstado estadoEntity = estadoRepository.findByPartidaId(partidaId).orElse(null);
        if (estadoEntity == null) {
            return new ApiResponseDTO(false, "No se encontró el estado de la partida", null);
        }

        estadoJuego estado = fromJson(estadoEntity.getEstadoJson());

        if (estado.isFinished()) {
            return new ApiResponseDTO(false, "La partida ya terminó", null);
        }

        if (!estado.isWaitingNext()) {
            return new ApiResponseDTO(false, "La baza actual todavía no ha terminado", null);
        }

        estado.setCurrentTrick(new ArrayList<>());
        estado.setWaitingNext(false);
        estado.setTrickNumber(estado.getTrickNumber() + 1);

        autoPlay(estado, partida);

        estadoEntity.setEstadoJson(toJson(estado));
        estadoRepository.save(estadoEntity);
        partidaRepository.save(partida);

        return new ApiResponseDTO(true, "Se avanzó a la siguiente baza", buildResponse(partida, estadoEntity.getEstadoJson()));
    }

    private void autoPlay(estadoJuego estado, partidaIndividual partida) {
        int humanIdx = reglasRocamborUtil.humanActiveIndex(estado.getSeatMap());

        while (!estado.isFinished() && !estado.isWaitingNext() && estado.getCurrentPlayer() != humanIdx) {
            int activeIdx = estado.getCurrentPlayer();

            cartaDTO leadCard = estado.getCurrentTrick().isEmpty() ? null : estado.getCurrentTrick().get(0).getCard();
            String leadSuit = null;
            if (leadCard != null) {
                leadSuit = (leadCard.getRank() == 1 && "bastos".equals(leadCard.getSuit()))
                        ? "bastos"
                        : leadCard.getSuit();
            }

            cartaDTO chosen = cpuRocamborUtil.chooseAiCard(
                    estado.getHands().get(activeIdx),
                    leadSuit,
                    estado.getTrump(),
                    leadCard
            );

            removeCard(estado.getHands().get(activeIdx), chosen);
            estado.getCurrentTrick().add(new jugadaDTO(activeIdx, chosen));

            if (estado.getCurrentTrick().size() == 3) {
                finishTrick(estado, partida);
                return;
            }

            estado.setCurrentPlayer(reglasRocamborUtil.nextSeat(activeIdx));
        }
    }

    private void finishTrick(estadoJuego estado, partidaIndividual partida) {
        cartaDTO leadCard = estado.getCurrentTrick().get(0).getCard();
        String leadSuit = (leadCard.getRank() == 1 && "bastos".equals(leadCard.getSuit()))
                ? "bastos"
                : leadCard.getSuit();

        jugadaDTO winner = estado.getCurrentTrick().get(0);

        for (int i = 1; i < estado.getCurrentTrick().size(); i++) {
            jugadaDTO play = estado.getCurrentTrick().get(i);
            if (reglasRocamborUtil.compareTrickCards(play.getCard(), winner.getCard(), leadSuit, estado.getTrump()) > 0) {
                winner = play;
            }
        }

        estado.getScores().set(winner.getSeat(), estado.getScores().get(winner.getSeat()) + 1);
        estado.setLastWinner(winner.getSeat());
        estado.setLeader(winner.getSeat());
        estado.setCurrentPlayer(winner.getSeat());
        estado.setWaitingNext(true);

        partida.setTurnoActual(winner.getSeat());
        partida.setTrickNumber(estado.getTrickNumber());
        partida.setTrump(estado.getTrump());

        if (estado.getTrickNumber() == 9) {
            estado.setFinished(true);
            estado.setWaitingNext(false);
            partida.setFinalizada(true);
            partida.setEstadoPartida("FINALIZADA");
            resolverResultadoFinal(estado, partida);
        }
    }

    private void resolverResultadoFinal(estadoJuego estado, partidaIndividual partida) {
        List<Integer> scoresBySeat = List.of(
                seatScore(estado, 0),
                seatScore(estado, 1),
                seatScore(estado, 2),
                seatScore(estado, 3)
        );

        int manSeat = estado.getManSeat();
        int manScore = scoresBySeat.get(manSeat);

        if (scoresBySeat.stream().filter(s -> s == 3).count() == 3 && scoresBySeat.get(estado.getDealer()) == 0) {
            partida.setResultado("EMPATE");
            partida.setGanadorSeat(null);
            actualizarEstadistica(partida.getUsuarioId(), "EMPATE", scoresBySeat.get(0));
            return;
        }

        boolean codillo = false;
        Integer ganadorSeat = null;

        for (int seat = 0; seat < scoresBySeat.size(); seat++) {
            if (seat != manSeat && seat != estado.getDealer() && scoresBySeat.get(seat) > manScore) {
                codillo = true;
                ganadorSeat = seat;
                break;
            }
        }

        if (codillo) {
            partida.setResultado("CODILLO");
            partida.setGanadorSeat(ganadorSeat);
            actualizarEstadistica(partida.getUsuarioId(), "DERROTA", scoresBySeat.get(0));
            return;
        }

        if (manScore >= 5) {
            partida.setResultado("VICTORIA");
            partida.setGanadorSeat(manSeat);
            actualizarEstadistica(partida.getUsuarioId(), "VICTORIA", scoresBySeat.get(0));
        } else {
            partida.setResultado("DERROTA");
            partida.setGanadorSeat(1);
            actualizarEstadistica(partida.getUsuarioId(), "DERROTA", scoresBySeat.get(0));
        }
    }

    private int seatScore(estadoJuego estado, int seat) {
        int idx = reglasRocamborUtil.activeIndexForSeat(estado.getSeatMap(), seat);
        return idx == -1 ? 0 : estado.getScores().get(idx);
    }

    private void actualizarEstadistica(Long usuarioId, String resultado, int puntosJugador) {
        estadisticaJugador estadistica = estadisticaRepository.findByUsuarioId(usuarioId)
                .orElseGet(() -> {
                    estadisticaJugador nueva = new estadisticaJugador();
                    nueva.setUsuarioId(usuarioId);
                    return nueva;
                });

        estadistica.setPartidasJugadas(estadistica.getPartidasJugadas() + 1);
        estadistica.setPuntosTotales(estadistica.getPuntosTotales() + puntosJugador);

        switch (resultado) {
            case "VICTORIA" -> estadistica.setVictorias(estadistica.getVictorias() + 1);
            case "DERROTA" -> estadistica.setDerrotas(estadistica.getDerrotas() + 1);
            case "EMPATE" -> estadistica.setEmpates(estadistica.getEmpates() + 1);
        }

        estadisticaRepository.save(estadistica);
    }

    private void removeCard(List<cartaDTO> cards, cartaDTO chosen) {
        cards.removeIf(c -> c.getRank() == chosen.getRank() && c.getSuit().equals(chosen.getSuit()));
    }

    private partidaEstadoResponseDTO buildResponse(partidaIndividual partida, String estadoJson) {
        partidaEstadoResponseDTO response = new partidaEstadoResponseDTO();
        response.setPartidaId(partida.getId());
        response.setEstadoPartida(partida.getEstadoPartida());
        response.setFinalizada(Boolean.TRUE.equals(partida.getFinalizada()));
        response.setResultado(partida.getResultado());
        response.setEstadoJson(estadoJson);
        return response;
    }

    private String toJson(estadoJuego estadoJuego) {
        try {
            return objectMapper.writeValueAsString(estadoJuego);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error al serializar el estado del juego", e);
        }
    }

    private estadoJuego fromJson(String json) {
        try {
            return objectMapper.readValue(json, estadoJuego.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error al deserializar el estado del juego", e);
        }
    }

    private void autoResolverPartidaSiHumanoEsDealer(estadoJuego estado, partidaIndividual partida) {
        int humanIdx = reglasRocamborUtil.humanActiveIndex(estado.getSeatMap());

        if (humanIdx != -1) {
            return;
        }

        while (!estado.isFinished()) {
            if (estado.isWaitingNext()) {
                estado.setCurrentTrick(new ArrayList<>());
                estado.setWaitingNext(false);
                estado.setTrickNumber(estado.getTrickNumber() + 1);
            }

            autoPlay(estado, partida);

            if (!estado.isWaitingNext() && !estado.isFinished()) {
                break;
            }
        }
    }
    
}
