package com.mycompany.productorpc;

import java.math.BigDecimal;
import java.rmi.Naming;
import java.util.List;
import java.util.Scanner;

/**
 * Cliente RMI para probar el servicio de Producto
 */
public class Client {
    
    private static IProductoService servicio;
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        try {
            // Conectar al servicio RMI usando Naming
            servicio = (IProductoService) Naming.lookup("rmi://localhost:1099/ProductoService");
            
            System.out.println("========================================");
            System.out.println("✅ CONECTADO AL SERVIDOR RPC");
            System.out.println("========================================\n");
            
            // Menú interactivo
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
            
        } catch (Exception e) {
            System.err.println("❌ Error en el cliente:");
            e.printStackTrace();
        }
    }
    
    private static void mostrarMenu() {
        System.out.println("\n========================================");
        System.out.println("  SISTEMA DE GESTIÓN DE PRODUCTOS (RPC)");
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
            boolean resultado = servicio.crear(producto);
            
            if (resultado) {
                System.out.println("\n✅ Producto creado exitosamente");
            } else {
                System.out.println("\n❌ No se pudo crear el producto");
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
            
            Producto producto = servicio.leerPorId(id);
            
            if (producto != null) {
                System.out.println("\n✅ Producto encontrado:");
                mostrarProducto(producto);
            } else {
                System.out.println("\n❌ Producto no encontrado");
            }
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void listarTodosLosProductos() {
        try {
            System.out.println("\n--- LISTADO DE TODOS LOS PRODUCTOS ---");
            List<Producto> productos = servicio.listarTodos();
            
            if (productos.isEmpty()) {
                System.out.println("No hay productos registrados");
            } else {
                System.out.println("\nTotal de productos: " + productos.size());
                System.out.println("─────────────────────────────────────────────────────────────────");
                for (Producto p : productos) {
                    mostrarProductoResumido(p);
                }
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
            
            List<Producto> productos = servicio.listarPorCategoria(categoria);
            
            if (productos.isEmpty()) {
                System.out.println("\n❌ No hay productos en la categoría: " + categoria);
            } else {
                System.out.println("\n✅ Productos encontrados: " + productos.size());
                System.out.println("─────────────────────────────────────────────────────────────────");
                for (Producto p : productos) {
                    mostrarProductoResumido(p);
                }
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
            
            Producto productoExistente = servicio.leerPorId(id);
            if (productoExistente == null) {
                System.out.println("❌ Producto no encontrado");
                return;
            }
            
            System.out.println("\nProducto actual:");
            mostrarProducto(productoExistente);
            System.out.println("\nIngresa los nuevos datos (deja en blanco para mantener el valor actual):");
            
            System.out.print("Código [" + productoExistente.getCodigo() + "]: ");
            String codigo = scanner.nextLine();
            if (codigo.trim().isEmpty()) codigo = productoExistente.getCodigo();
            
            System.out.print("Nombre [" + productoExistente.getNombre() + "]: ");
            String nombre = scanner.nextLine();
            if (nombre.trim().isEmpty()) nombre = productoExistente.getNombre();
            
            System.out.print("Categoría [" + productoExistente.getCategoria() + "]: ");
            String categoria = scanner.nextLine();
            if (categoria.trim().isEmpty()) categoria = productoExistente.getCategoria();
            
            System.out.print("Precio de compra [" + productoExistente.getPrecioCompra() + "]: ");
            String precioCompraStr = scanner.nextLine();
            BigDecimal precioCompra = precioCompraStr.trim().isEmpty() ? 
                productoExistente.getPrecioCompra() : new BigDecimal(precioCompraStr);
            
            System.out.print("Precio de venta [" + productoExistente.getPrecioVenta() + "]: ");
            String precioVentaStr = scanner.nextLine();
            BigDecimal precioVenta = precioVentaStr.trim().isEmpty() ? 
                productoExistente.getPrecioVenta() : new BigDecimal(precioVentaStr);
            
            System.out.print("Stock [" + productoExistente.getStock() + "]: ");
            String stockStr = scanner.nextLine();
            int stock = stockStr.trim().isEmpty() ? 
                productoExistente.getStock() : Integer.parseInt(stockStr);
            
            System.out.print("Proveedor [" + productoExistente.getProveedor() + "]: ");
            String proveedor = scanner.nextLine();
            if (proveedor.trim().isEmpty()) proveedor = productoExistente.getProveedor();
            
            Producto productoActualizado = new Producto(id, codigo, nombre, categoria, 
                precioCompra, precioVenta, stock, proveedor);
            
            boolean resultado = servicio.actualizar(productoActualizado);
            
            if (resultado) {
                System.out.println("\n✅ Producto actualizado exitosamente");
            } else {
                System.out.println("\n❌ No se pudo actualizar el producto");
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
            
            Producto producto = servicio.leerPorId(id);
            if (producto == null) {
                System.out.println("❌ Producto no encontrado");
                return;
            }
            
            System.out.println("\nProducto a eliminar:");
            mostrarProducto(producto);
            System.out.print("\n¿Estás seguro de eliminar este producto? (S/N): ");
            String confirmacion = scanner.nextLine();
            
            if (confirmacion.equalsIgnoreCase("S")) {
                boolean resultado = servicio.eliminar(id);
                if (resultado) {
                    System.out.println("\n✅ Producto eliminado exitosamente");
                } else {
                    System.out.println("\n❌ No se pudo eliminar el producto");
                }
            } else {
                System.out.println("\n❌ Operación cancelada");
            }
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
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
