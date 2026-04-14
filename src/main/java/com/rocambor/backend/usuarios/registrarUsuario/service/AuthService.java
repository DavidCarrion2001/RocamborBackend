package com.rocambor.backend.usuarios.registrarUsuario.service;

import com.rocambor.backend.usuarios.registrarUsuario.dto.ApiResponseDTO;
import com.rocambor.backend.usuarios.registrarUsuario.dto.LoginResponseDTO;
import com.rocambor.backend.usuarios.registrarUsuario.dto.iniciarCuenta.iniciarCuenta;
import com.rocambor.backend.usuarios.registrarUsuario.dto.registrarDTO;
import com.rocambor.backend.usuarios.registrarUsuario.dto.verificarCodigoDTO;
import com.rocambor.backend.usuarios.registrarUsuario.generarCodigoConfirmacion;
import com.rocambor.backend.usuarios.registrarUsuario.usuarioRepository.usuarioPendienteRepo;
import com.rocambor.backend.usuarios.registrarUsuario.usuarioRepository.usuarioRepo;
import com.rocambor.backend.usuarios.usuario;
import com.rocambor.backend.usuarios.usuarioPendiente;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AuthService {

    private final usuarioRepo usuarioRepository;
    private final usuarioPendienteRepo usuarioPendienteRepository;
    private final correoService correoService;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(usuarioRepo usuarioRepository,
                       usuarioPendienteRepo usuarioPendienteRepository,
                       correoService correoService,
                       BCryptPasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioPendienteRepository = usuarioPendienteRepository;
        this.correoService = correoService;
        this.passwordEncoder = passwordEncoder;
    }

    public ApiResponseDTO registrarUsuario(registrarDTO request) {
        String correo = request.getCorreo().trim().toLowerCase();
        String nickname = request.getNickname().trim();

        if (usuarioRepository.existsByCorreoAndActivo(correo, 1)) {
            return new ApiResponseDTO(false, "Ese correo ya tiene una cuenta creada y activa");
        }

        if (usuarioPendienteRepository.existsByCorreo(correo)) {
            return new ApiResponseDTO(false, "Ese correo ya tiene un registro pendiente de verificación");
        }

        if (usuarioRepository.existsByNicknameAndActivo(nickname, 1)) {
            return new ApiResponseDTO(false, "Ese nickname ya pertenece a una cuenta activa");
        }

        if (usuarioPendienteRepository.existsByNickname(nickname)) {
            return new ApiResponseDTO(false, "Ese nickname ya está reservado en un registro pendiente");
        }

        String codigo = generarCodigoConfirmacion.generarCodigo6Digitos();

        try {
            correoService.enviarCodigoVerificacion(correo, codigo);
        } catch (Exception e) {
            return new ApiResponseDTO(false, "No se pudo enviar el correo de verificación");
        }

        usuarioPendiente pendiente = new usuarioPendiente();
        pendiente.setNombre(request.getNombre().trim());
        pendiente.setApellidoPaterno(request.getApellidoPaterno().trim());
        pendiente.setApellidoMaterno(request.getApellidoMaterno().trim());
        pendiente.setCorreo(correo);
        pendiente.setContrasena(passwordEncoder.encode(request.getContrasena().trim()));
        pendiente.setNickname(nickname);
        pendiente.setCodigoVerificacion(codigo);
        pendiente.setExpiracionCodigoVerificacion(LocalDateTime.now().plusMinutes(15));

        usuarioPendienteRepository.save(pendiente);

        return new ApiResponseDTO(true, "Código enviado. Revisa tu correo para completar el registro");
    }

    public ApiResponseDTO verificarCodigo(verificarCodigoDTO request) {
        String correo = request.getCorreo().trim().toLowerCase();
        String codigo = request.getCodigo().trim();

        Optional<usuarioPendiente> pendienteOptional = usuarioPendienteRepository.findByCorreo(correo);

        if (pendienteOptional.isEmpty()) {
            return new ApiResponseDTO(false, "No existe un registro pendiente para este correo");
        }

        usuarioPendiente pendiente = pendienteOptional.get();

        if (LocalDateTime.now().isAfter(pendiente.getExpiracionCodigoVerificacion())) {
            return new ApiResponseDTO(false, "El código ha expirado");
        }

        if (!pendiente.getCodigoVerificacion().equals(codigo)) {
            return new ApiResponseDTO(false, "El código ingresado es incorrecto");
        }

        Optional<usuario> usuarioExistenteOptional = usuarioRepository.findByCorreo(correo);

        if (usuarioExistenteOptional.isPresent()) {
            usuario usuarioExistente = usuarioExistenteOptional.get();

            if (usuarioExistente.getActivo() != null && usuarioExistente.getActivo() == 1) {
                return new ApiResponseDTO(false, "Ya existe una cuenta activa con ese correo");
            }

            usuarioExistente.setNombre(pendiente.getNombre());
            usuarioExistente.setApellidoPaterno(pendiente.getApellidoPaterno());
            usuarioExistente.setApellidoMaterno(pendiente.getApellidoMaterno());
            usuarioExistente.setContrasena(pendiente.getContrasena());
            usuarioExistente.setNickname(pendiente.getNickname());
            usuarioExistente.setActivo(1);
            usuarioExistente.setCorreoVerificado(true);
            usuarioExistente.setCodigoVerificacion(null);
            usuarioExistente.setExpiracionCodigoVerificacion(null);

            usuarioRepository.save(usuarioExistente);
        } else {
            usuario nuevoUsuario = new usuario();
            nuevoUsuario.setNombre(pendiente.getNombre());
            nuevoUsuario.setApellidoPaterno(pendiente.getApellidoPaterno());
            nuevoUsuario.setApellidoMaterno(pendiente.getApellidoMaterno());
            nuevoUsuario.setCorreo(pendiente.getCorreo());
            nuevoUsuario.setContrasena(pendiente.getContrasena());
            nuevoUsuario.setNickname(pendiente.getNickname());
            nuevoUsuario.setActivo(1);
            nuevoUsuario.setCorreoVerificado(true);
            nuevoUsuario.setCodigoVerificacion(null);
            nuevoUsuario.setExpiracionCodigoVerificacion(null);

            usuarioRepository.save(nuevoUsuario);
        }

        usuarioPendienteRepository.delete(pendiente);

        return new ApiResponseDTO(true, "Cuenta creada correctamente");
    }

    public ApiResponseDTO reenviarCodigo(String correo) {

        Optional<usuarioPendiente> pendienteOptional = usuarioPendienteRepository.findByCorreo(correo);

        if (pendienteOptional.isEmpty()) {
            return new ApiResponseDTO(false, "No existe un registro pendiente para este correo");
        }

        usuarioPendiente pendiente = pendienteOptional.get();

        String nuevoCodigo = generarCodigoConfirmacion.generarCodigo6Digitos();

        try {
            correoService.enviarCodigoVerificacion(correo, nuevoCodigo);
        } catch (Exception e) {
            return new ApiResponseDTO(false, "No se pudo reenviar el código");
        }

        pendiente.setCodigoVerificacion(nuevoCodigo);
        pendiente.setExpiracionCodigoVerificacion(LocalDateTime.now().plusMinutes(15));

        usuarioPendienteRepository.save(pendiente);

        return new ApiResponseDTO(true, "Se envió un nuevo código de verificación");
    }

    public ApiResponseDTO iniciarSesion(iniciarCuenta request) {
        String usuarioIngresado = request.getUsuario().trim();
        String usuarioIngresadoLower = usuarioIngresado.toLowerCase();
        String contrasenaIngresada = request.getContrasena().trim();

        Optional<usuario> usuarioOptional = usuarioRepository.findByCorreoOrNickname(
                usuarioIngresadoLower,
                usuarioIngresado
        );

        if (usuarioOptional.isEmpty()) {
            return new ApiResponseDTO(false, "El correo o nickname no existe");
        }

        usuario usuarioEncontrado = usuarioOptional.get();

        if (usuarioEncontrado.getActivo() == null || usuarioEncontrado.getActivo() != 1) {
            return new ApiResponseDTO(false, "La cuenta no está activa");
        }

        if (usuarioEncontrado.getCorreoVerificado() == null || !usuarioEncontrado.getCorreoVerificado()) {
            return new ApiResponseDTO(false, "La cuenta aún no ha sido verificada");
        }

        boolean passwordValida = passwordEncoder.matches(
                contrasenaIngresada,
                usuarioEncontrado.getContrasena()
        );

        if (!passwordValida) {
            return new ApiResponseDTO(false, "La contraseña es incorrecta");
        }

        LoginResponseDTO loginData = new LoginResponseDTO(usuarioEncontrado.getId());

        return new ApiResponseDTO(
                true,
                "Bienvenido, " + usuarioEncontrado.getNickname(),
                loginData
        );
    }

}
