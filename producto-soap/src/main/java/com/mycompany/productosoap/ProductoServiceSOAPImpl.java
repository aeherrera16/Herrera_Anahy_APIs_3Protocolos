package com.mycompany.productosoap;

import jakarta.jws.WebService;
import jakarta.xml.ws.WebServiceException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación del servicio web SOAP para Producto
 * Incluye manejo de SOAP Faults y validaciones
 */
@WebService(endpointInterface = "com.mycompany.productosoap.IProductoServiceSOAP")
public class ProductoServiceSOAPImpl implements IProductoServiceSOAP {
    
    private final String url = "jdbc:mysql://localhost:3306/productosdb";
    private final String usuario = "root";
    private final String clave = "";

    public ProductoServiceSOAPImpl() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ Driver JDBC MySQL cargado correctamente.");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Error al cargar el driver JDBC: " + e.getMessage());
            throw new WebServiceException("Error al cargar el driver de base de datos", e);
        }
    }

    @Override
    public boolean crear(Producto producto) {
        // Validaciones
        if (producto == null) {
            throw new WebServiceException("SOAP Fault: El producto no puede ser nulo");
        }
        if (producto.getCodigo() == null || producto.getCodigo().trim().isEmpty()) {
            throw new WebServiceException("SOAP Fault: El código del producto es requerido");
        }
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            throw new WebServiceException("SOAP Fault: El nombre del producto es requerido");
        }
        if (producto.getPrecioVenta() != null && producto.getPrecioVenta().doubleValue() < 0) {
            throw new WebServiceException("SOAP Fault: El precio de venta no puede ser negativo");
        }
        if (producto.getStock() < 0) {
            throw new WebServiceException("SOAP Fault: El stock no puede ser negativo");
        }
        
        // Verificar código duplicado
        if (existeCodigo(producto.getCodigo())) {
            throw new WebServiceException("SOAP Fault: Ya existe un producto con el código: " + producto.getCodigo());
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
            System.out.println("✅ [SOAP] Producto creado: " + producto.getNombre());
            return filasAfectadas > 0;
            
        } catch (SQLIntegrityConstraintViolationException e) {
            System.err.println("❌ [SOAP] Código duplicado: " + e.getMessage());
            throw new WebServiceException("SOAP Fault: Código duplicado - " + producto.getCodigo());
        } catch (SQLException e) {
            System.err.println("❌ [SOAP] Error al crear producto: " + e.getMessage());
            throw new WebServiceException("SOAP Fault: Error de base de datos - " + e.getMessage());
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

    @Override
    public Producto leerPorId(int idProducto) {
        // Validación
        if (idProducto <= 0) {
            throw new WebServiceException("SOAP Fault: El ID del producto debe ser mayor a 0");
        }
        
        String sql = "SELECT * FROM producto WHERE id_producto = ?";
        
        try (Connection conn = DriverManager.getConnection(url, usuario, clave);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idProducto);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extraerProductoDeResultSet(rs);
            }
            throw new WebServiceException("SOAP Fault: No existe producto con ID: " + idProducto);
            
        } catch (SQLException e) {
            System.err.println("❌ [SOAP] Error al leer producto: " + e.getMessage());
            throw new WebServiceException("SOAP Fault: Error de base de datos - " + e.getMessage());
        }
    }

    @Override
    public List<Producto> listarTodos() {
        String sql = "SELECT * FROM producto ORDER BY id_producto";
        List<Producto> productos = new ArrayList<>();
        
        try (Connection conn = DriverManager.getConnection(url, usuario, clave);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                productos.add(extraerProductoDeResultSet(rs));
            }
            
            System.out.println("✅ [SOAP] Se listaron " + productos.size() + " productos");
            return productos;
            
        } catch (SQLException e) {
            System.err.println("❌ [SOAP] Error al listar productos: " + e.getMessage());
            throw new WebServiceException("SOAP Fault: Error al listar productos - " + e.getMessage());
        }
    }

    @Override
    public List<Producto> listarPorCategoria(String categoria) {
        // Validación
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new WebServiceException("SOAP Fault: La categoría no puede estar vacía");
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
            
            System.out.println("✅ [SOAP] Se listaron " + productos.size() + " productos de categoría: " + categoria);
            return productos;
            
        } catch (SQLException e) {
            System.err.println("❌ [SOAP] Error al listar productos por categoría: " + e.getMessage());
            throw new WebServiceException("SOAP Fault: Error de base de datos - " + e.getMessage());
        }
    }

    @Override
    public boolean actualizar(Producto producto) {
        // Validaciones
        if (producto == null) {
            throw new WebServiceException("SOAP Fault: El producto no puede ser nulo");
        }
        if (producto.getIdProducto() <= 0) {
            throw new WebServiceException("SOAP Fault: ID de producto inválido");
        }
        if (producto.getCodigo() == null || producto.getCodigo().trim().isEmpty()) {
            throw new WebServiceException("SOAP Fault: El código del producto es requerido");
        }
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            throw new WebServiceException("SOAP Fault: El nombre del producto es requerido");
        }
        
        // Verificar que el producto existe
        if (!existeProducto(producto.getIdProducto())) {
            throw new WebServiceException("SOAP Fault: No existe producto con ID: " + producto.getIdProducto());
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
            System.out.println("✅ [SOAP] Producto actualizado: " + producto.getNombre());
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ [SOAP] Error al actualizar producto: " + e.getMessage());
            throw new WebServiceException("SOAP Fault: Error de base de datos - " + e.getMessage());
        }
    }

    @Override
    public boolean eliminar(int idProducto) {
        // Validación
        if (idProducto <= 0) {
            throw new WebServiceException("SOAP Fault: El ID del producto debe ser mayor a 0");
        }
        
        // Verificar que el producto existe
        if (!existeProducto(idProducto)) {
            throw new WebServiceException("SOAP Fault: No existe producto con ID: " + idProducto);
        }
        
        String sql = "DELETE FROM producto WHERE id_producto = ?";
        
        try (Connection conn = DriverManager.getConnection(url, usuario, clave);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idProducto);
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ [SOAP] Producto eliminado con ID: " + idProducto);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            System.err.println("❌ [SOAP] Error al eliminar producto: " + e.getMessage());
            throw new WebServiceException("SOAP Fault: Error de base de datos - " + e.getMessage());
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
