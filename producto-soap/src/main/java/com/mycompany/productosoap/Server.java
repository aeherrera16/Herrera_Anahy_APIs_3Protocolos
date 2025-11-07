package com.mycompany.productosoap;

import jakarta.xml.ws.Endpoint;

/**
 * Servidor SOAP para el servicio de Producto
 */
public class Server {
    
    public static void main(String[] args) {
        String url = "http://localhost:8080/ProductoServiceSOAP";
        
        try {
            // Publicar el servicio web
            Endpoint.publish(url, new ProductoServiceSOAPImpl());
            
            System.out.println("========================================");
            System.out.println("🌐 SERVIDOR SOAP DE PRODUCTOS INICIADO");
            System.out.println("========================================");
            System.out.println("URL: " + url);
            System.out.println("WSDL: " + url + "?wsdl");
            System.out.println("Estado: Escuchando peticiones...");
            System.out.println("========================================");
            System.out.println("\nPresiona Ctrl+C para detener el servidor");
            
            // Mantener el servidor activo
            Thread.currentThread().join();
            
        } catch (Exception e) {
            System.err.println("❌ Error al iniciar el servidor SOAP:");
            e.printStackTrace();
        }
    }
}
