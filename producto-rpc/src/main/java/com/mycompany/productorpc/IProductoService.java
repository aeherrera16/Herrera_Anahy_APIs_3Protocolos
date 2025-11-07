package com.mycompany.productorpc;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Interfaz remota que define las operaciones CRUD para Producto
 */
public interface IProductoService extends Remote {
    
    /**
     * Crea un nuevo producto en la base de datos
     * @param producto Objeto producto a crear
     * @return true si se creó exitosamente, false en caso contrario
     * @throws RemoteException
     */
    boolean crear(Producto producto) throws RemoteException;
    
    /**
     * Obtiene un producto por su ID
     * @param idProducto ID del producto a buscar
     * @return Producto encontrado o null si no existe
     * @throws RemoteException
     */
    Producto leerPorId(int idProducto) throws RemoteException;
    
    /**
     * Obtiene todos los productos
     * @return Lista de todos los productos
     * @throws RemoteException
     */
    List<Producto> listarTodos() throws RemoteException;
    
    /**
     * Obtiene productos por categoría
     * @param categoria Categoría a buscar
     * @return Lista de productos de esa categoría
     * @throws RemoteException
     */
    List<Producto> listarPorCategoria(String categoria) throws RemoteException;
    
    /**
     * Actualiza un producto existente
     * @param producto Producto con los datos actualizados
     * @return true si se actualizó exitosamente, false en caso contrario
     * @throws RemoteException
     */
    boolean actualizar(Producto producto) throws RemoteException;
    
    /**
     * Elimina un producto por su ID
     * @param idProducto ID del producto a eliminar
     * @return true si se eliminó exitosamente, false en caso contrario
     * @throws RemoteException
     */
    boolean eliminar(int idProducto) throws RemoteException;
}
