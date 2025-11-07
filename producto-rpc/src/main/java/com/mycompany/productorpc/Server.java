package com.mycompany.productorpc;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Servidor RMI para el servicio de Producto
 */
public class Server {
    
    public static void main(String[] args) {
        try {
            // Configurar propiedades del sistema para RMI
            System.setProperty("java.rmi.server.hostname", "localhost");
            
            // Crear el registro RMI en el puerto 1099
            Registry registry = LocateRegistry.createRegistry(1099);
            
            // Crear la instancia del servicio
            IProductoService servicio = new ProductoServiceImpl();
            
            // Registrar el servicio con el nombre "ProductoService"
            registry.rebind("ProductoService", servicio);
            
            System.out.println("========================================");
            System.out.println("🚀 SERVIDOR RPC CORRIENDO");
            System.out.println("========================================");
            System.out.println("Puerto: 1099");
            System.out.println("========================================");
            
            // Mantener el servidor activo
            Thread.currentThread().join();
            
        } catch (Exception e) {
            System.err.println("❌ Error al iniciar el servidor RPC:");
            e.printStackTrace();
        }
    }
}
