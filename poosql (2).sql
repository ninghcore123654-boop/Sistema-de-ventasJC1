CREATE DATABASE SistemaVentaElectronico;

USE SistemaVentaElectronico;

-- ==========================================
-- TABLA CLIENTE
-- ==========================================

CREATE TABLE Cliente(

    id INT AUTO_INCREMENT PRIMARY KEY,

    correo VARCHAR(100) NOT NULL UNIQUE,

    contrasena VARCHAR(100) NOT NULL,

    direccion VARCHAR(200) NOT NULL,

    telefono VARCHAR(20) NOT NULL

);

-- ==========================================
-- TABLA PRODUCTO
-- ==========================================

CREATE TABLE Producto(

    id INT AUTO_INCREMENT PRIMARY KEY,

    nombre VARCHAR(100) NOT NULL,

    precio DECIMAL(10,2) NOT NULL CHECK(precio>0),

    stock INT NOT NULL CHECK(stock>=0)

);

-- ==========================================
-- TABLA PEDIDO
-- ==========================================

CREATE TABLE Pedido(

    id INT AUTO_INCREMENT PRIMARY KEY,

    id_cliente INT NOT NULL,

    fecha DATETIME DEFAULT CURRENT_TIMESTAMP,

    total DECIMAL(10,2) NOT NULL,

    estado VARCHAR(30) DEFAULT 'REALIZADO',

    FOREIGN KEY(id_cliente)
    REFERENCES Cliente(id)

);

-- ==========================================
-- TABLA DETALLE DEL PEDIDO
-- ==========================================

CREATE TABLE DetallePedido(

    id INT AUTO_INCREMENT PRIMARY KEY,

    id_pedido INT NOT NULL,

    id_producto INT NOT NULL,

    cantidad INT NOT NULL,

    precio DECIMAL(10,2) NOT NULL,

    subtotal DECIMAL(10,2) NOT NULL,

    FOREIGN KEY(id_pedido)
    REFERENCES Pedido(id),

    FOREIGN KEY(id_producto)
    REFERENCES Producto(id)

);

-- ==========================================
-- CLIENTES DE PRUEBA
-- ==========================================

INSERT INTO Cliente(correo,contrasena,direccion,telefono)
VALUES

('juan@gmail.com','123456','Arequipa','987654321'),

('maria@gmail.com','654321','Lima','912345678'),

('carlos@gmail.com','abc123','Cusco','999888777');

-- ==========================================
-- PRODUCTOS
-- ==========================================

INSERT INTO Producto(nombre,precio,stock)
VALUES

('Laptop Lenovo IdeaPad',2599.90,10),

('Laptop HP Pavilion',3199.90,8),

('Monitor Samsung 24"',699.90,15),

('Monitor LG 27"',999.90,12),

('Teclado Mecánico Redragon',189.90,20),

('Mouse Logitech G203',129.90,25),

('Auriculares HyperX Cloud II',349.90,18),

('Parlante JBL Flip 6',499.90,10),

('Memoria USB Kingston 64GB',45.90,40),

('Disco SSD Kingston 1TB',329.90,15),

('Disco Duro Externo Seagate 2TB',429.90,10),

('Webcam Logitech C920',279.90,12),

('Impresora Epson L3250',799.90,8),

('Router TP-Link Archer C6',229.90,15),

('Tablet Samsung Galaxy Tab A9',899.90,10),

('Smartphone Samsung Galaxy A36',1399.90,12),

('Smartwatch Xiaomi Redmi Watch 5',349.90,20),

('Cargador USB-C 65W',79.90,30),

('Cable HDMI 2 Metros',29.90,50),

('Silla Gamer Cougar Armor',899.90,6);

-- ==========================================
-- CONSULTAS
-- ==========================================

SELECT * FROM Cliente;

SELECT * FROM Producto;

SELECT * FROM Pedido;

SELECT * FROM DetallePedido;