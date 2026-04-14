package com.rocambor.backend.usuarios.registrarUsuario.usuarioRepository;

import com.rocambor.backend.usuarios.usuarioPendiente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface usuarioPendienteRepo extends JpaRepository<usuarioPendiente, Integer> {

    boolean existsByCorreo(String correo);

    boolean existsByNickname(String nickname);

    Optional<usuarioPendiente> findByCorreo(String correo);

}
