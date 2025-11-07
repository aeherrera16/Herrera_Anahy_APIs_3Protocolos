package com.mycompany.productosockets;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.math.BigDecimal;
import java.net.Socket;
import java.util.List;
import java.util.Scanner;

/**
 * Cliente basado en Sockets para el servicio de Producto
 */
public class Client {
    
    private static final String HOST = "localhost";
    private static final int PUERTO = 5001;
    private static Scanner scanner = new Scanner(System.in);
    private static Gson gson = new Gson();
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("🔌 CLIENTE SOCKETS DE PRODUCTOS");
        System.out.println("========================================\n");
        
        boolean continuar = true;
        while (continuar) {
            mostrarMenu();
            int opcion = leerOpcion();
            
            switch (opcion) {
                case 1:
                    crearProducto();
                    break;
                case 2:
                    leerProductoPorId();
                    break;
                case 3:
                    listarTodosLosProductos();
                    break;
                case 4:
                    listarProductosPorCategoria();
                    break;
                case 5:
                    actualizarProducto();
                    break;
                case 6:
                    eliminarProducto();
                    break;
                case 0:
                    continuar = false;
                    System.out.println("\n👋 Hasta pronto!");
                    break;
                default:
                    System.out.println("❌ Opción inválida");
            }
            
            if (continuar) {
                System.out.println("\nPresiona Enter para continuar...");
                scanner.nextLine();
            }
        }
    }
    
    private static void mostrarMenu() {
        System.out.println("\n========================================");
        System.out.println("  SISTEMA DE GESTIÓN DE PRODUCTOS (SOCKETS)");
        System.out.println("========================================");
        System.out.println("1. Crear producto");
        System.out.println("2. Buscar producto por ID");
        System.out.println("3. Listar todos los productos");
        System.out.println("4. Listar productos por categoría");
        System.out.println("5. Actualizar producto");
        System.out.println("6. Eliminar producto");
        System.out.println("0. Salir");
        System.out.println("========================================");
        System.out.print("Selecciona una opción: ");
    }
    
    private static int leerOpcion() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    private static void crearProducto() {
        try {
            System.out.println("\n--- CREAR NUEVO PRODUCTO ---");
            System.out.print("Código: ");
            String codigo = scanner.nextLine();
            System.out.print("Nombre: ");
            String nombre = scanner.nextLine();
            System.out.print("Categoría: ");
            String categoria = scanner.nextLine();
            System.out.print("Precio de compra: ");
            BigDecimal precioCompra = new BigDecimal(scanner.nextLine());
            System.out.print("Precio de venta: ");
            BigDecimal precioVenta = new BigDecimal(scanner.nextLine());
            System.out.print("Stock: ");
            int stock = Integer.parseInt(scanner.nextLine());
            System.out.print("Proveedor: ");
            String proveedor = scanner.nextLine();
            
            Producto producto = new Producto(codigo, nombre, categoria, precioCompra, precioVenta, stock, proveedor);
            String productoJson = gson.toJson(producto);
            
            Peticion peticion = new Peticion("CREAR", productoJson);
            Respuesta respuesta = enviarPeticion(peticion);
            
            if (respuesta.isExito()) {
                System.out.println("\n✅ " + respuesta.getMensaje());
            } else {
                System.out.println("\n❌ " + respuesta.getMensaje());
            }
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void leerProductoPorId() {
        try {
            System.out.println("\n--- BUSCAR PRODUCTO POR ID ---");
            System.out.print("ID del producto: ");
            int id = Integer.parseInt(scanner.nextLine());
            
            JsonObject json = new JsonObject();
            json.addProperty("id", id);
            
            Peticion peticion = new Peticion("LEER", gson.toJson(json));
            Respuesta respuesta = enviarPeticion(peticion);
            
            if (respuesta.isExito()) {
                Producto producto = gson.fromJson(respuesta.getDatos(), Producto.class);
                System.out.println("\n✅ Producto encontrado:");
                mostrarProducto(producto);
            } else {
                System.out.println("\n❌ " + respuesta.getMensaje());
            }
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void listarTodosLosProductos() {
        try {
            System.out.println("\n--- LISTADO DE TODOS LOS PRODUCTOS ---");
            
            Peticion peticion = new Peticion("LISTAR", "{}");
            Respuesta respuesta = enviarPeticion(peticion);
            
            if (respuesta.isExito()) {
                List<Producto> productos = gson.fromJson(respuesta.getDatos(), 
                    new TypeToken<List<Producto>>(){}.getType());
                
                if (productos.isEmpty()) {
                    System.out.println("No hay productos registrados");
                } else {
                    System.out.println("\n" + respuesta.getMensaje());
                    System.out.println("─────────────────────────────────────────────────────────────────");
                    for (Producto p : productos) {
                        mostrarProductoResumido(p);
                    }
                }
            } else {
                System.out.println("\n❌ " + respuesta.getMensaje());
            }
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void listarProductosPorCategoria() {
        try {
            System.out.println("\n--- BUSCAR PRODUCTOS POR CATEGORÍA ---");
            System.out.print("Categoría: ");
            String categoria = scanner.nextLine();
            
            JsonObject json = new JsonObject();
            json.addProperty("categoria", categoria);
            
            Peticion peticion = new Peticion("LISTAR_CATEGORIA", gson.toJson(json));
            Respuesta respuesta = enviarPeticion(peticion);
            
            if (respuesta.isExito()) {
                List<Producto> productos = gson.fromJson(respuesta.getDatos(), 
                    new TypeToken<List<Producto>>(){}.getType());
                
                if (productos.isEmpty()) {
                    System.out.println("\n❌ No hay productos en la categoría: " + categoria);
                } else {
                    System.out.println("\n✅ " + respuesta.getMensaje());
                    System.out.println("─────────────────────────────────────────────────────────────────");
                    for (Producto p : productos) {
                        mostrarProductoResumido(p);
                    }
                }
            } else {
                System.out.println("\n❌ " + respuesta.getMensaje());
            }
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void actualizarProducto() {
        try {
            System.out.println("\n--- ACTUALIZAR PRODUCTO ---");
            System.out.print("ID del producto a actualizar: ");
            int id = Integer.parseInt(scanner.nextLine());
            
            System.out.print("Código: ");
            String codigo = scanner.nextLine();
            System.out.print("Nombre: ");
            String nombre = scanner.nextLine();
            System.out.print("Categoría: ");
            String categoria = scanner.nextLine();
            System.out.print("Precio de compra: ");
            BigDecimal precioCompra = new BigDecimal(scanner.nextLine());
            System.out.print("Precio de venta: ");
            BigDecimal precioVenta = new BigDecimal(scanner.nextLine());
            System.out.print("Stock: ");
            int stock = Integer.parseInt(scanner.nextLine());
            System.out.print("Proveedor: ");
            String proveedor = scanner.nextLine();
            
            Producto producto = new Producto(id, codigo, nombre, categoria, 
                precioCompra, precioVenta, stock, proveedor);
            String productoJson = gson.toJson(producto);
            
            Peticion peticion = new Peticion("ACTUALIZAR", productoJson);
            Respuesta respuesta = enviarPeticion(peticion);
            
            if (respuesta.isExito()) {
                System.out.println("\n✅ " + respuesta.getMensaje());
            } else {
                System.out.println("\n❌ " + respuesta.getMensaje());
            }
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void eliminarProducto() {
        try {
            System.out.println("\n--- ELIMINAR PRODUCTO ---");
            System.out.print("ID del producto a eliminar: ");
            int id = Integer.parseInt(scanner.nextLine());
            
            System.out.print("¿Estás seguro de eliminar este producto? (S/N): ");
            String confirmacion = scanner.nextLine();
            
            if (confirmacion.equalsIgnoreCase("S")) {
                JsonObject json = new JsonObject();
                json.addProperty("id", id);
                
                Peticion peticion = new Peticion("ELIMINAR", gson.toJson(json));
                Respuesta respuesta = enviarPeticion(peticion);
                
                if (respuesta.isExito()) {
                    System.out.println("\n✅ " + respuesta.getMensaje());
                } else {
                    System.out.println("\n❌ " + respuesta.getMensaje());
                }
            } else {
                System.out.println("\n❌ Operación cancelada");
            }
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    /**
     * Envía una petición al servidor y recibe la respuesta
     */
    private static Respuesta enviarPeticion(Peticion peticion) {
        try (Socket socket = new Socket(HOST, PUERTO);
             ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream())) {
            
            // Enviar petición
            salida.writeObject(peticion);
            salida.flush();
            
            // Recibir respuesta
            Respuesta respuesta = (Respuesta) entrada.readObject();
            return respuesta;
            
        } catch (Exception e) {
            System.err.println("❌ Error de conexión: " + e.getMessage());
            return new Respuesta(false, "Error de conexión con el servidor", null);
        }
    }
    
    private static void mostrarProducto(Producto p) {
        System.out.println("  ID: " + p.getIdProducto());
        System.out.println("  Código: " + p.getCodigo());
        System.out.println("  Nombre: " + p.getNombre());
        System.out.println("  Categoría: " + p.getCategoria());
        System.out.println("  Precio compra: $" + p.getPrecioCompra());
        System.out.println("  Precio venta: $" + p.getPrecioVenta());
        System.out.println("  Stock: " + p.getStock() + " unidades");
        System.out.println("  Proveedor: " + p.getProveedor());
    }
    
    private static void mostrarProductoResumido(Producto p) {
        System.out.printf("ID: %-4d | %-10s | %-30s | Stock: %-4d | $%-8.2f%n",
            p.getIdProducto(), p.getCodigo(), p.getNombre(), p.getStock(), p.getPrecioVenta());
    }
}
