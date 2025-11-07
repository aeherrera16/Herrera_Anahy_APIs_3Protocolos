package com.mycompany.productosockets;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

/**
 * Servidor basado en Sockets para el servicio de Producto
 */
public class Server {
    
    private static final int PUERTO = 5001;
    private static ProductoDAO productoDAO;
    private static Gson gson;
    
    public static void main(String[] args) {
        productoDAO = new ProductoDAO();
        gson = new Gson();
        
        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            System.out.println("========================================");
            System.out.println("🔌 SERVIDOR SOCKETS DE PRODUCTOS INICIADO");
            System.out.println("========================================");
            System.out.println("Puerto: " + PUERTO);
            System.out.println("Estado: Esperando conexiones...");
            System.out.println("========================================\n");
            
            while (true) {
                Socket clienteSocket = serverSocket.accept();
                System.out.println("✅ Cliente conectado desde: " + clienteSocket.getInetAddress().getHostAddress());
                
                // Crear un hilo para atender al cliente
                new Thread(new ManejadorCliente(clienteSocket)).start();
            }
            
        } catch (IOException e) {
            System.err.println("❌ Error en el servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Clase interna para manejar las peticiones de cada cliente en un hilo separado
     */
    static class ManejadorCliente implements Runnable {
        private Socket socket;
        
        public ManejadorCliente(Socket socket) {
            this.socket = socket;
        }
        
        @Override
        public void run() {
            try (ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream());
                 ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream())) {
                
                // Leer la petición del cliente
                Peticion peticion = (Peticion) entrada.readObject();
                System.out.println("📥 Petición recibida: " + peticion.getOperacion());
                
                // Procesar la petición
                Respuesta respuesta = procesarPeticion(peticion);
                
                // Enviar la respuesta al cliente
                salida.writeObject(respuesta);
                salida.flush();
                System.out.println("📤 Respuesta enviada: " + respuesta.getMensaje());
                
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("❌ Error al atender cliente: " + e.getMessage());
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    System.err.println("❌ Error al cerrar socket: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * Procesa una petición y devuelve la respuesta correspondiente
     */
    private static Respuesta procesarPeticion(Peticion peticion) {
        String operacion = peticion.getOperacion();
        String datos = peticion.getDatos();
        
        try {
            switch (operacion) {
                case "CREAR":
                    return crearProducto(datos);
                    
                case "LEER":
                    return leerProducto(datos);
                    
                case "LISTAR":
                    return listarProductos();
                    
                case "LISTAR_CATEGORIA":
                    return listarPorCategoria(datos);
                    
                case "ACTUALIZAR":
                    return actualizarProducto(datos);
                    
                case "ELIMINAR":
                    return eliminarProducto(datos);
                    
                default:
                    return new Respuesta(false, "Operación no válida", null);
            }
        } catch (IllegalArgumentException e) {
            // Errores de validación
            System.err.println("⚠️ Error de validación: " + e.getMessage());
            return new Respuesta(false, "Error de validación: " + e.getMessage(), null);
        } catch (RuntimeException e) {
            // Errores de base de datos u otros
            System.err.println("⚠️ Error en procesamiento: " + e.getMessage());
            return new Respuesta(false, "Error del servidor: " + e.getMessage(), null);
        } catch (Exception e) {
            // Cualquier otro error inesperado
            System.err.println("⚠️ Error inesperado: " + e.getMessage());
            e.printStackTrace();
            return new Respuesta(false, "Error inesperado: " + e.getMessage(), null);
        }
    }
    
    private static Respuesta crearProducto(String datos) {
        Producto producto = gson.fromJson(datos, Producto.class);
        boolean exito = productoDAO.crear(producto);
        
        if (exito) {
            return new Respuesta(true, "Producto creado exitosamente", null);
        } else {
            return new Respuesta(false, "No se pudo crear el producto", null);
        }
    }
    
    private static Respuesta leerProducto(String datos) {
        JsonObject json = gson.fromJson(datos, JsonObject.class);
        int id = json.get("id").getAsInt();
        
        Producto producto = productoDAO.leerPorId(id);
        
        if (producto != null) {
            String productoJson = gson.toJson(producto);
            return new Respuesta(true, "Producto encontrado", productoJson);
        } else {
            return new Respuesta(false, "Producto no encontrado", null);
        }
    }
    
    private static Respuesta listarProductos() {
        List<Producto> productos = productoDAO.listarTodos();
        String productosJson = gson.toJson(productos);
        return new Respuesta(true, "Productos listados: " + productos.size(), productosJson);
    }
    
    private static Respuesta listarPorCategoria(String datos) {
        JsonObject json = gson.fromJson(datos, JsonObject.class);
        String categoria = json.get("categoria").getAsString();
        
        List<Producto> productos = productoDAO.listarPorCategoria(categoria);
        String productosJson = gson.toJson(productos);
        return new Respuesta(true, "Productos encontrados: " + productos.size(), productosJson);
    }
    
    private static Respuesta actualizarProducto(String datos) {
        Producto producto = gson.fromJson(datos, Producto.class);
        boolean exito = productoDAO.actualizar(producto);
        
        if (exito) {
            return new Respuesta(true, "Producto actualizado exitosamente", null);
        } else {
            return new Respuesta(false, "No se pudo actualizar el producto", null);
        }
    }
    
    private static Respuesta eliminarProducto(String datos) {
        JsonObject json = gson.fromJson(datos, JsonObject.class);
        int id = json.get("id").getAsInt();
        
        boolean exito = productoDAO.eliminar(id);
        
        if (exito) {
            return new Respuesta(true, "Producto eliminado exitosamente", null);
        } else {
            return new Respuesta(false, "No se pudo eliminar el producto", null);
        }
    }
}
