package com.mycompany.productosockets;

import java.io.Serializable;

/**
 * Clase que representa una respuesta del servidor al cliente
 */
public class Respuesta implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private boolean exito;
    private String mensaje;
    private String datos; // JSON con los datos de respuesta
    
    public Respuesta() {
    }
    
    public Respuesta(boolean exito, String mensaje, String datos) {
        this.exito = exito;
        this.mensaje = mensaje;
        this.datos = datos;
    }
    
    public boolean isExito() {
        return exito;
    }
    
    public void setExito(boolean exito) {
        this.exito = exito;
    }
    
    public String getMensaje() {
        return mensaje;
    }
    
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
    
    public String getDatos() {
        return datos;
    }
    
    public void setDatos(String datos) {
        this.datos = datos;
    }
    
    @Override
    public String toString() {
        return "Respuesta{exito=" + exito + ", mensaje='" + mensaje + "', datos='" + datos + "'}";
    }
}
