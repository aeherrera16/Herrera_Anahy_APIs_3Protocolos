-- ========================================
-- Script de Creación de Base de Datos
-- Sistema CRUD Multiservicio (SOAP, RPC, Sockets)
-- Entidad: Producto
-- ========================================

-- Eliminar la base de datos si existe
DROP DATABASE IF EXISTS productosdb;

-- Crear la base de datos
CREATE DATABASE productosdb;

-- Usar la base de datos
USE productosdb;

-- Crear la tabla de productos
CREATE TABLE producto (
    id_producto INT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identificador único del producto',
    codigo VARCHAR(20) NOT NULL UNIQUE COMMENT 'Código interno o SKU',
    nombre VARCHAR(100) NOT NULL COMMENT 'Nombre del producto',
    categoria VARCHAR(50) NOT NULL COMMENT 'Categoría o tipo',
    precio_compra DECIMAL(10,2) NOT NULL COMMENT 'Precio de compra',
    precio_venta DECIMAL(10,2) NOT NULL COMMENT 'Precio de venta',
    stock INT NOT NULL DEFAULT 0 COMMENT 'Unidades disponibles',
    proveedor VARCHAR(100) NOT NULL COMMENT 'Nombre o id del proveedor',
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Fecha de registro del producto'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insertar datos de ejemplo
INSERT INTO producto (codigo, nombre, categoria, precio_compra, precio_venta, stock, proveedor) VALUES
('PROD001', 'Laptop HP Pavilion 15', 'Electrónica', 450.00, 650.00, 15, 'TechSupply S.A.'),
('PROD002', 'Mouse Logitech M185', 'Accesorios', 8.50, 15.99, 50, 'TechSupply S.A.'),
('PROD003', 'Teclado Mecánico RGB', 'Accesorios', 35.00, 59.99, 30, 'Gaming World'),
('PROD004', 'Monitor Samsung 24"', 'Electrónica', 120.00, 189.99, 20, 'Display Plus'),
('PROD005', 'Cable HDMI 2m', 'Cables', 3.50, 7.99, 100, 'Cables Express'),
('PROD006', 'Audífonos Sony WH-1000XM4', 'Audio', 180.00, 299.99, 12, 'Audio Pro'),
('PROD007', 'Webcam Logitech C920', 'Accesorios', 45.00, 79.99, 25, 'TechSupply S.A.'),
('PROD008', 'SSD Kingston 1TB', 'Almacenamiento', 65.00, 109.99, 40, 'Storage Inc.'),
('PROD009', 'Router TP-Link AC1200', 'Redes', 25.00, 45.99, 35, 'Network Solutions'),
('PROD010', 'Impresora Epson EcoTank', 'Impresión', 250.00, 399.99, 8, 'Office Depot');

-- Crear índices para mejorar el rendimiento
CREATE INDEX idx_codigo ON producto(codigo);
CREATE INDEX idx_categoria ON producto(categoria);
CREATE INDEX idx_nombre ON producto(nombre);

-- ========================================
-- Consultas de Verificación
-- ========================================

-- Ver estructura de la tabla
DESCRIBE producto;

-- Ver todos los productos
SELECT * FROM producto;

-- Contar productos totales
SELECT COUNT(*) as total_productos FROM producto;

-- Productos por categoría
SELECT categoria, COUNT(*) as cantidad FROM producto GROUP BY categoria;
