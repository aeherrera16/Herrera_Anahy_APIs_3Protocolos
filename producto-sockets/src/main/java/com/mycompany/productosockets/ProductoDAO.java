package com.mycompany.productosockets;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de acceso a datos para Producto con manejo mejorado de errores
 */
public class ProductoDAO {
    
    private final String url = "jdbc:mysql://localhost:3306/productosdb";
    private final String usuario = "root";
    private final String clave = "";

    public ProductoDAO() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ Driver JDBC MySQL cargado correctamente.");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Error al cargar el driver JDBC: " + e.getMessage());
            throw new RuntimeException("Error al cargar el driver de base de datos", e);
        }
    }

    public boolean crear(Producto producto) {
        // Validaciones
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
        if (producto.getCodigo() == null || producto.getCodigo().trim().isEmpty()) {
            throw new IllegalArgumentException("El código del producto es requerido");
        }
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es requerido");
        }
        if (producto.getStock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        
        // Verificar código duplicado
        if (existeCodigo(producto.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un producto con el código: " + producto.getCodigo());
        }
        
        String sql = "INSERT INTO producto (codigo, nombre, categoria, precio_compra, precio_venta, stock, proveedor) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(url, usuario, clave);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, producto.getCodigo());
            stmt.setString(2, producto.getNombre());
            stmt.setString(3, producto.getCategoria());
            stmt.setBigDecimal(4, producto.getPrecioCompra());
            stmt.setBigDecimal(5, producto.getPrecioVenta());
            stmt.setInt(6, producto.getStock());
            stmt.setString(7, producto.getProveedor());
            
            int filasAfectadas = stmt.executeUpdate();
            System.out.println("✅ [Sockets] Producto creado: " + producto.getNombre());
            return filasAfectadas > 0;
            
        } catch (SQLIntegrityConstraintViolationException e) {
            System.err.println("❌ [Sockets] Código duplicado: " + e.getMessage());
            throw new IllegalArgumentException("Código duplicado: " + producto.getCodigo());
        } catch (SQLException e) {
            System.err.println("❌ [Sockets] Error al crear producto: " + e.getMessage());
            throw new RuntimeException("Error de base de datos: " + e.getMessage());
        }
    }
    
    /**
     * Verifica si ya existe un producto con el código dado
     */
    private boolean existeCodigo(String codigo) {
        String sql = "SELECT COUNT(*) FROM producto WHERE codigo = ?";
        try (Connection conn = DriverManager.getConnection(url, usuario, clave);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codigo);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al verificar código: " + e.getMessage());
        }
        return false;
    }

    public Producto leerPorId(int idProducto) {
        // Validación
        if (idProducto <= 0) {
            throw new IllegalArgumentException("El ID del producto debe ser mayor a 0");
        }
        
        String sql = "SELECT * FROM producto WHERE id_producto = ?";
        
        try (Connection conn = DriverManager.getConnection(url, usuario, clave);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idProducto);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extraerProductoDeResultSet(rs);
            }
            throw new IllegalArgumentException("No existe producto con ID: " + idProducto);
            
        } catch (SQLException e) {
            System.err.println("❌ [Sockets] Error al leer producto: " + e.getMessage());
            throw new RuntimeException("Error de base de datos: " + e.getMessage());
        }
    }

    public List<Producto> listarTodos() {
        String sql = "SELECT * FROM producto ORDER BY id_producto";
        List<Producto> productos = new ArrayList<>();
        
        try (Connection conn = DriverManager.getConnection(url, usuario, clave);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                productos.add(extraerProductoDeResultSet(rs));
            }
            
            System.out.println("✅ [Sockets] Se listaron " + productos.size() + " productos");
            return productos;
            
        } catch (SQLException e) {
            System.err.println("❌ [Sockets] Error al listar productos: " + e.getMessage());
            throw new RuntimeException("Error de base de datos: " + e.getMessage());
        }
    }

    public List<Producto> listarPorCategoria(String categoria) {
        // Validación
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría no puede estar vacía");
        }
        
        String sql = "SELECT * FROM producto WHERE categoria = ? ORDER BY nombre";
        List<Producto> productos = new ArrayList<>();
        
        try (Connection conn = DriverManager.getConnection(url, usuario, clave);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, categoria);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                productos.add(extraerProductoDeResultSet(rs));
            }
            
            System.out.println("✅ [Sockets] Se listaron " + productos.size() + " productos de categoría: " + categoria);
            return productos;
            
        } catch (SQLException e) {
            System.err.println("❌ [Sockets] Error al listar productos por categoría: " + e.getMessage());
            throw new RuntimeException("Error de base de datos: " + e.getMessage());
        }
    }

    public boolean actualizar(Producto producto) {
        // Validaciones
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
        if (producto.getIdProducto() <= 0) {
            throw new IllegalArgumentException("ID de producto inválido");
        }
        if (producto.getCodigo() == null || producto.getCodigo().trim().isEmpty()) {
            throw new IllegalArgumentException("El código del producto es requerido");
        }
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es requerido");
        }
        
        // Verificar que el producto existe
        if (!existeProducto(producto.getIdProducto())) {
            throw new IllegalArgumentException("No existe producto con ID: " + producto.getIdProducto());
        }
        
        String sql = "UPDATE producto SET codigo = ?, nombre = ?, categoria = ?, " +
                     "precio_compra = ?, precio_venta = ?, stock = ?, proveedor = ? " +
                     "WHERE id_producto = ?";
        
        try (Connection conn = DriverManager.getConnection(url, usuario, clave);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, producto.getCodigo());
            stmt.setString(2, producto.getNombre());
            stmt.setString(3, producto.getCategoria());
            stmt.setBigDecimal(4, producto.getPrecioCompra());
            stmt.setBigDecimal(5, producto.getPrecioVenta());
            stmt.setInt(6, producto.getStock());
            stmt.setString(7, producto.getProveedor());
            stmt.setInt(8, producto.getIdProducto());
            
            int filasAfectadas = stmt.executeUpdate();
            System.out.println("✅ [Sockets] Producto actualizado: " + producto.getNombre());
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ [Sockets] Error al actualizar producto: " + e.getMessage());
            throw new RuntimeException("Error de base de datos: " + e.getMessage());
        }
    }

    public boolean eliminar(int idProducto) {
        // Validación
        if (idProducto <= 0) {
            throw new IllegalArgumentException("El ID del producto debe ser mayor a 0");
        }
        
        // Verificar que el producto existe
        if (!existeProducto(idProducto)) {
            throw new IllegalArgumentException("No existe producto con ID: " + idProducto);
        }
        
        String sql = "DELETE FROM producto WHERE id_producto = ?";
        
        try (Connection conn = DriverManager.getConnection(url, usuario, clave);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idProducto);
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ [Sockets] Producto eliminado con ID: " + idProducto);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            System.err.println("❌ [Sockets] Error al eliminar producto: " + e.getMessage());
            throw new RuntimeException("Error de base de datos: " + e.getMessage());
        }
    }
    
    /**
     * Verifica si existe un producto con el ID dado
     */
    private boolean existeProducto(int idProducto) {
        String sql = "SELECT COUNT(*) FROM producto WHERE id_producto = ?";
        try (Connection conn = DriverManager.getConnection(url, usuario, clave);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idProducto);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al verificar producto: " + e.getMessage());
        }
        return false;
    }

    private Producto extraerProductoDeResultSet(ResultSet rs) throws SQLException {
        return new Producto(
            rs.getInt("id_producto"),
            rs.getString("codigo"),
            rs.getString("nombre"),
            rs.getString("categoria"),
            rs.getBigDecimal("precio_compra"),
            rs.getBigDecimal("precio_venta"),
            rs.getInt("stock"),
            rs.getString("proveedor")
        );
    }
}
