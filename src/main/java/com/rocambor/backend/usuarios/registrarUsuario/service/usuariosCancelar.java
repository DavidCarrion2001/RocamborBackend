package com.rocambor.backend.usuarios.registrarUsuario.service;


import com.rocambor.backend.usuarios.registrarUsuario.dto.ApiResponseDTO;
import com.rocambor.backend.usuarios.registrarUsuario.dto.CancelarCuentaRequestDTO;
import com.rocambor.backend.usuarios.registrarUsuario.dto.CancelarRegistroPendienteRequestDTO;
import com.rocambor.backend.usuarios.registrarUsuario.usuarioRepository.usuarioPendienteRepo;
import com.rocambor.backend.usuarios.registrarUsuario.usuarioRepository.usuarioRepo;
import com.rocambor.backend.usuarios.usuario;
import com.rocambor.backend.usuarios.usuarioPendiente;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class usuariosCancelar {


    private final usuarioRepo usuarioRepository;
    private final usuarioPendienteRepo usuarioPendienteRepository;

    public usuariosCancelar(usuarioRepo usuarioRepository,
                            usuarioPendienteRepo usuarioPendienteRepository) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioPendienteRepository = usuarioPendienteRepository;
    }

    public ApiResponseDTO cancelarRegistroPendiente(CancelarRegistroPendienteRequestDTO request) {
        String correo = request.getCorreo().trim().toLowerCase();

        Optional<usuarioPendiente> usuarioPendienteOptional = usuarioPendienteRepository.findByCorreo(correo);

        if (usuarioPendienteOptional.isEmpty()) {
            return new ApiResponseDTO(false, "No existe un registro pendiente para este correo");
        }

        usuarioPendiente usuarioPendiente = usuarioPendienteOptional.get();
        usuarioPendienteRepository.delete(usuarioPendiente);

        return new ApiResponseDTO(true, "El registro pendiente fue cancelado correctamente");
    }

    public ApiResponseDTO cancelarCuentaCreada(CancelarCuentaRequestDTO request) {
        String correo = request.getCorreo().trim().toLowerCase();

        Optional<usuario> usuarioOptional = usuarioRepository.findByCorreo(correo);

        if (usuarioOptional.isEmpty()) {
            return new ApiResponseDTO(false, "No existe una cuenta creada con ese correo");
        }

        usuario usuario = usuarioOptional.get();

        if (usuario.getActivo() != null && usuario.getActivo() == 0) {
            return new ApiResponseDTO(false, "La cuenta ya se encuentra cancelada");
        }

        usuario.setActivo(0);
        usuarioRepository.save(usuario);

        return new ApiResponseDTO(true, "La cuenta fue cancelada correctamente");
    }

}
