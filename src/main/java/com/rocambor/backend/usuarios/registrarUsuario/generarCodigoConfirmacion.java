package com.rocambor.backend.usuarios.registrarUsuario;

import java.util.Random;

public class generarCodigoConfirmacion {

    private generarCodigoConfirmacion() {
    }

    public static String generarCodigo6Digitos() {
        Random random = new Random();
        int numero = 100000 + random.nextInt(900000);
        return String.valueOf(numero);
    }

}
