package com.mycompany.productosoap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import java.util.List;

/**
 * Interfaz del servicio web SOAP para operaciones CRUD de Producto
 */
@WebService
public interface IProductoServiceSOAP {
    
    @WebMethod
    boolean crear(@WebParam(name = "producto") Producto producto);
    
    @WebMethod
    Producto leerPorId(@WebParam(name = "idProducto") int idProducto);
    
    @WebMethod
    List<Producto> listarTodos();
    
    @WebMethod
    List<Producto> listarPorCategoria(@WebParam(name = "categoria") String categoria);
    
    @WebMethod
    boolean actualizar(@WebParam(name = "producto") Producto producto);
    
    @WebMethod
    boolean eliminar(@WebParam(name = "idProducto") int idProducto);
}
