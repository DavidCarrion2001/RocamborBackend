package com.rocambor.backend.usuarios.registrarUsuario.service;


import com.rocambor.backend.usuarios.registrarUsuario.dto.ApiResponseDTO;
import com.rocambor.backend.usuarios.registrarUsuario.dto.PerfilUsuarioDTO;
import com.rocambor.backend.usuarios.registrarUsuario.dto.editarUsuario.EditarPerfilRequestDTO;
import com.rocambor.backend.usuarios.registrarUsuario.usuarioRepository.usuarioRepo;
import com.rocambor.backend.usuarios.usuario;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PerfilUsuarioService {

    private final usuarioRepo usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public PerfilUsuarioService(usuarioRepo usuarioRepository,
                                BCryptPasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public ApiResponseDTO obtenerPerfilPorId(Integer id) {
        Optional<usuario> usuarioOptional = usuarioRepository.findById(id);

        if (usuarioOptional.isEmpty()) {
            return new ApiResponseDTO(false, "No se encontró el usuario");
        }

        usuario usuarioEncontrado = usuarioOptional.get();

        PerfilUsuarioDTO data = new PerfilUsuarioDTO(
                usuarioEncontrado.getId(),
                usuarioEncontrado.getNombre(),
                usuarioEncontrado.getApellidoPaterno(),
                usuarioEncontrado.getApellidoMaterno(),
                usuarioEncontrado.getCorreo(),
                usuarioEncontrado.getNickname(),
                usuarioEncontrado.getCorreoVerificado(),
                usuarioEncontrado.getActivo()
        );

        return new ApiResponseDTO(true, "Perfil obtenido correctamente", data);
    }

    public ApiResponseDTO actualizarPerfil(Integer id, EditarPerfilRequestDTO request) {
        Optional<usuario> usuarioOptional = usuarioRepository.findById(id);

        if (usuarioOptional.isEmpty()) {
            return new ApiResponseDTO(false, "No se encontró el usuario");
        }

        usuario usuarioEncontrado = usuarioOptional.get();

        String nuevoCorreo = request.getCorreo().trim().toLowerCase();
        String nuevoNickname = request.getNickname().trim();

        Optional<usuario> usuarioConCorreo = usuarioRepository.findByCorreo(nuevoCorreo);
        if (usuarioConCorreo.isPresent() && !usuarioConCorreo.get().getId().equals(id)) {
            return new ApiResponseDTO(false, "Ese correo ya está siendo usado por otra cuenta");
        }

        Optional<usuario> usuarioConNickname = usuarioRepository.findByNickname(nuevoNickname);
        if (usuarioConNickname.isPresent() && !usuarioConNickname.get().getId().equals(id)) {
            return new ApiResponseDTO(false, "Ese nickname ya está siendo usado por otra cuenta");
        }

        usuarioEncontrado.setNombre(request.getNombre().trim());
        usuarioEncontrado.setApellidoPaterno(request.getApellidoPaterno().trim());
        usuarioEncontrado.setApellidoMaterno(request.getApellidoMaterno().trim());
        usuarioEncontrado.setCorreo(nuevoCorreo);
        usuarioEncontrado.setNickname(nuevoNickname);

        if (request.getContrasena() != null && !request.getContrasena().trim().isEmpty()) {
            usuarioEncontrado.setContrasena(passwordEncoder.encode(request.getContrasena().trim()));
        }

        usuarioRepository.save(usuarioEncontrado);

        return new ApiResponseDTO(true, "Perfil actualizado correctamente");
    }

}
