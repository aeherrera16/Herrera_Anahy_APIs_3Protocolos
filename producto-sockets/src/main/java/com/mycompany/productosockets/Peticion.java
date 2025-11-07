package com.mycompany.productosockets;

import java.io.Serializable;

/**
 * Clase que representa una petición del cliente al servidor
 */
public class Peticion implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String operacion; // CREAR, LEER, LISTAR, LISTAR_CATEGORIA, ACTUALIZAR, ELIMINAR
    private String datos; // JSON con los datos necesarios para la operación
    
    public Peticion() {
    }
    
    public Peticion(String operacion, String datos) {
        this.operacion = operacion;
        this.datos = datos;
    }
    
    public String getOperacion() {
        return operacion;
    }
    
    public void setOperacion(String operacion) {
        this.operacion = operacion;
    }
    
    public String getDatos() {
        return datos;
    }
    
    public void setDatos(String datos) {
        this.datos = datos;
    }
    
    @Override
    public String toString() {
        return "Peticion{operacion='" + operacion + "', datos='" + datos + "'}";
    }
}
