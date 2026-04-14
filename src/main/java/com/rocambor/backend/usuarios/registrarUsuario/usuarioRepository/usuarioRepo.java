package com.rocambor.backend.usuarios.registrarUsuario.usuarioRepository;

import com.rocambor.backend.usuarios.usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface usuarioRepo extends JpaRepository<usuario, Integer> {

    Optional<usuario> findByCorreo(String correo);

    Optional<usuario> findByCorreoOrNickname(String correo, String nickname);

    Optional<usuario> findByNickname(String nickname);

    boolean existsByCorreo(String correo);

    boolean existsByCorreoAndActivo(String correo, Integer activo);

    boolean existsByNickname(String nickname);

    boolean existsByNicknameAndActivo(String nickname, Integer activo);
}
