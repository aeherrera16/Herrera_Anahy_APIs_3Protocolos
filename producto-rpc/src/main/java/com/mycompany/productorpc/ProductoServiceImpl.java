package com.mycompany.productorpc;

import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación del servicio remoto de Producto usando RMI
 */
public class ProductoServiceImpl extends UnicastRemoteObject implements IProductoService {
    
    private final String url = "jdbc:mysql://localhost:3306/productosdb";
    private final String usuario = "root";
    private final String clave = "";

    public ProductoServiceImpl() throws RemoteException {
        super();
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ Driver JDBC MySQL cargado correctamente.");
        } catch (ClassNotFoundException e) {
            throw new RemoteException("❌ Error al cargar el driver JDBC", e);
        }
    }

    @Override
    public boolean crear(Producto producto) throws RemoteException {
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
            System.out.println("✅ Producto creado: " + producto.getNombre());
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al crear producto: " + e.getMessage());
            throw new RemoteException("Error al crear producto", e);
        }
    }

    @Override
    public Producto leerPorId(int idProducto) throws RemoteException {
        String sql = "SELECT * FROM producto WHERE id_producto = ?";
        
        try (Connection conn = DriverManager.getConnection(url, usuario, clave);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idProducto);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extraerProductoDeResultSet(rs);
            }
            return null;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al leer producto: " + e.getMessage());
            throw new RemoteException("Error al leer producto", e);
        }
    }

    @Override
    public List<Producto> listarTodos() throws RemoteException {
        String sql = "SELECT * FROM producto ORDER BY id_producto";
        List<Producto> productos = new ArrayList<>();
        
        try (Connection conn = DriverManager.getConnection(url, usuario, clave);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                productos.add(extraerProductoDeResultSet(rs));
            }
            
            System.out.println("✅ Se listaron " + productos.size() + " productos");
            return productos;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar productos: " + e.getMessage());
            throw new RemoteException("Error al listar productos", e);
        }
    }

    @Override
    public List<Producto> listarPorCategoria(String categoria) throws RemoteException {
        String sql = "SELECT * FROM producto WHERE categoria = ? ORDER BY nombre";
        List<Producto> productos = new ArrayList<>();
        
        try (Connection conn = DriverManager.getConnection(url, usuario, clave);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, categoria);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                productos.add(extraerProductoDeResultSet(rs));
            }
            
            System.out.println("✅ Se listaron " + productos.size() + " productos de la categoría: " + categoria);
            return productos;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar productos por categoría: " + e.getMessage());
            throw new RemoteException("Error al listar productos por categoría", e);
        }
    }

    @Override
    public boolean actualizar(Producto producto) throws RemoteException {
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
            System.out.println("✅ Producto actualizado: " + producto.getNombre());
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar producto: " + e.getMessage());
            throw new RemoteException("Error al actualizar producto", e);
        }
    }

    @Override
    public boolean eliminar(int idProducto) throws RemoteException {
        String sql = "DELETE FROM producto WHERE id_producto = ?";
        
        try (Connection conn = DriverManager.getConnection(url, usuario, clave);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idProducto);
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Producto eliminado con ID: " + idProducto);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar producto: " + e.getMessage());
            throw new RemoteException("Error al eliminar producto", e);
        }
    }

    /**
     * Método auxiliar para extraer un Producto de un ResultSet
     */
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
