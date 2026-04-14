package com.rocambor.backend.usuarios.registrarUsuario.controller;

import com.rocambor.backend.usuarios.registrarUsuario.dto.*;
import com.rocambor.backend.usuarios.registrarUsuario.dto.editarUsuario.EditarPerfilRequestDTO;
import com.rocambor.backend.usuarios.registrarUsuario.dto.iniciarCuenta.iniciarCuenta;
import com.rocambor.backend.usuarios.registrarUsuario.service.AuthService;
import com.rocambor.backend.usuarios.registrarUsuario.service.PerfilUsuarioService;
import com.rocambor.backend.usuarios.registrarUsuario.service.usuariosCancelar;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/registrar")
public class usuarioController {

    private final AuthService authService;
    private final usuariosCancelar usuarioService;
    private final PerfilUsuarioService perfilUsuarioService;

    public usuarioController(
            AuthService authService,
            usuariosCancelar usuarioService,
            PerfilUsuarioService perfilUsuarioService
    ) {
        this.authService = authService;
        this.usuarioService = usuarioService;
        this.perfilUsuarioService = perfilUsuarioService;
    }

    @PostMapping("/registro")
    public ResponseEntity<ApiResponseDTO> registrar(@Valid @RequestBody registrarDTO request) {
        return ResponseEntity.ok(authService.registrarUsuario(request));
    }

    @PostMapping("/verificar-codigo")
    public ResponseEntity<ApiResponseDTO> verificarCodigo(@Valid @RequestBody verificarCodigoDTO request) {
        return ResponseEntity.ok(authService.verificarCodigo(request));
    }

    @PostMapping("/reenviar-codigo")
    public ResponseEntity<ApiResponseDTO> reenviarCodigo(@RequestParam String correo) {
        return ResponseEntity.ok(authService.reenviarCodigo(correo));
    }

    @PostMapping("/cancelar-registro-pendiente")
    public ResponseEntity<ApiResponseDTO> cancelarRegistroPendiente(
            @Valid @RequestBody CancelarRegistroPendienteRequestDTO request) {
        return ResponseEntity.ok(usuarioService.cancelarRegistroPendiente(request));
    }

    @PostMapping("/cancelar-cuenta")
    public ResponseEntity<ApiResponseDTO> cancelarCuentaCreada(
            @Valid @RequestBody CancelarCuentaRequestDTO request) {
        return ResponseEntity.ok(usuarioService.cancelarCuentaCreada(request));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponseDTO> iniciarSesion(@Valid @RequestBody iniciarCuenta request) {
        return ResponseEntity.ok(authService.iniciarSesion(request));
    }

    @GetMapping("/perfil/{id}")
    public ResponseEntity<ApiResponseDTO> obtenerPerfil(@PathVariable Integer id) {
        return ResponseEntity.ok(perfilUsuarioService.obtenerPerfilPorId(id));
    }

    @PutMapping("/perfil/{id}")
    public ResponseEntity<ApiResponseDTO> actualizarPerfil(
            @PathVariable Integer id,
            @Valid @RequestBody EditarPerfilRequestDTO request) {
        return ResponseEntity.ok(perfilUsuarioService.actualizarPerfil(id, request));
    }

}
