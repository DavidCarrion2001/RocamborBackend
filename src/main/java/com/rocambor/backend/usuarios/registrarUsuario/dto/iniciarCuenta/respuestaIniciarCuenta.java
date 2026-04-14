package com.rocambor.backend.usuarios.registrarUsuario.dto.iniciarCuenta;

public class respuestaIniciarCuenta {

    private int resultado;
    private String mensaje;

    public respuestaIniciarCuenta() {
    }

    public respuestaIniciarCuenta(int resultado, String mensaje) {
        this.resultado = resultado;
        this.mensaje = mensaje;
    }

    public int getResultado() {
        return resultado;
    }

    public void setResultado(int resultado) {
        this.resultado = resultado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

}
