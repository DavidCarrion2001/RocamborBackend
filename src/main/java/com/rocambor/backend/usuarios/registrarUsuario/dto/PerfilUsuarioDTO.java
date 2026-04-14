package com.rocambor.backend.usuarios.registrarUsuario.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class PerfilUsuarioDTO {

    private Integer id;
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String correo;
    private String nickname;
    private Boolean correoVerificado;
    private Integer activo;

}
