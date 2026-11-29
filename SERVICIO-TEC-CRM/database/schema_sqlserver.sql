-- ========================================================================
-- SCRIPT DDL: BASE DE DATOS SERVICIO-TEC CRM EN MICROSOFT SQL SERVER
-- PROYECTO FINAL - PROGRAMACION ORIENTADA A OBJETOS (UTP)
-- ========================================================================

USE master;
GO

IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'ServicioTecCRM_DB')
BEGIN
    CREATE DATABASE ServicioTecCRM_DB;
    PRINT 'Base de datos ServicioTecCRM_DB creada exitosamente.';
END
GO

USE ServicioTecCRM_DB;
GO

-- 1. TABLA CLIENTES
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Clientes' AND xtype='U')
BEGIN
    CREATE TABLE Clientes (
        id VARCHAR(20) PRIMARY KEY,
        nombre VARCHAR(120) NOT NULL,
        telefono VARCHAR(20),
        email VARCHAR(100),
        direccion VARCHAR(150),
        tipo_documento VARCHAR(10) DEFAULT 'DNI',
        total_servicios INT DEFAULT 0,
        nivel VARCHAR(20) DEFAULT 'REGULAR'
    );
    PRINT 'Tabla Clientes creada.';
END
GO

-- 2. TABLA TECNICOS
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Tecnicos' AND xtype='U')
BEGIN
    CREATE TABLE Tecnicos (
        id VARCHAR(20) PRIMARY KEY,
        nombre VARCHAR(120) NOT NULL,
        telefono VARCHAR(20),
        email VARCHAR(100),
        especialidad VARCHAR(100),
        disponible BIT DEFAULT 1,
        ordenes_atendidas INT DEFAULT 0
    );
    PRINT 'Tabla Tecnicos creada.';
END
GO

-- 3. TABLA DISPOSITIVOS
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Dispositivos' AND xtype='U')
BEGIN
    CREATE TABLE Dispositivos (
        codigo VARCHAR(30) PRIMARY KEY,
        tipo VARCHAR(30) NOT NULL,
        marca VARCHAR(50) NOT NULL,
        modelo VARCHAR(50) NOT NULL,
        numero_serie VARCHAR(50),
        observaciones VARCHAR(255),
        extra_cargador BIT DEFAULT 0,
        extra_pasta BIT DEFAULT 0,
        extra_imei VARCHAR(30),
        extra_bateria INT DEFAULT 100
    );
    PRINT 'Tabla Dispositivos creada.';
END
GO

-- 4. TABLA REPUESTOS
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Repuestos' AND xtype='U')
BEGIN
    CREATE TABLE Repuestos (
        codigo VARCHAR(30) PRIMARY KEY,
        nombre VARCHAR(120) NOT NULL,
        precio_unitario DECIMAL(10,2) NOT NULL,
        stock INT NOT NULL,
        stock_minimo INT DEFAULT 3
    );
    PRINT 'Tabla Repuestos creada.';
END
GO

-- 5. TABLA ORDENES DE SERVICIO
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Ordenes' AND xtype='U')
BEGIN
    CREATE TABLE Ordenes (
        codigo VARCHAR(30) PRIMARY KEY,
        fecha_ingreso VARCHAR(30) NOT NULL,
        tipo_servicio VARCHAR(30) NOT NULL,
        falla_reportada VARCHAR(255),
        diagnostico VARCHAR(255),
        costo_mano_obra DECIMAL(10,2) DEFAULT 0.0,
        estado VARCHAR(30) NOT NULL,
        cliente_id VARCHAR(20) REFERENCES Clientes(id),
        tecnico_id VARCHAR(20) REFERENCES Tecnicos(id),
        dispositivo_codigo VARCHAR(30) REFERENCES Dispositivos(codigo)
    );
    PRINT 'Tabla Ordenes creada.';
END
GO

-- 6. TABLA DETALLES ORDEN (COMPOSICIÓN)
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='DetallesOrden' AND xtype='U')
BEGIN
    CREATE TABLE DetallesOrden (
        id VARCHAR(40) PRIMARY KEY,
        orden_codigo VARCHAR(30) REFERENCES Ordenes(codigo) ON DELETE CASCADE,
        repuesto_codigo VARCHAR(30) REFERENCES Repuestos(codigo),
        cantidad INT NOT NULL,
        precio_aplicado DECIMAL(10,2) NOT NULL,
        subtotal DECIMAL(10,2) NOT NULL
    );
    PRINT 'Tabla DetallesOrden creada.';
END
GO

-- 7. TABLA HISTORIAL ORDEN (COMPOSICIÓN)
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='HistorialOrden' AND xtype='U')
BEGIN
    CREATE TABLE HistorialOrden (
        id INT IDENTITY(1,1) PRIMARY KEY,
        orden_codigo VARCHAR(30) REFERENCES Ordenes(codigo) ON DELETE CASCADE,
        fecha_hora VARCHAR(30) NOT NULL,
        estado VARCHAR(30) NOT NULL,
        responsable VARCHAR(60),
        observacion VARCHAR(255)
    );
    PRINT 'Tabla HistorialOrden creada.';
END
GO

-- 8. TABLA COMPROBANTES FISCALES
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Comprobantes' AND xtype='U')
BEGIN
    CREATE TABLE Comprobantes (
        numero_serie VARCHAR(30) PRIMARY KEY,
        tipo_comprobante VARCHAR(20) NOT NULL,
        fecha_emision VARCHAR(30) NOT NULL,
        orden_codigo VARCHAR(30) REFERENCES Ordenes(codigo),
        metodo_pago VARCHAR(30) NOT NULL,
        subtotal_base DECIMAL(10,2) NOT NULL,
        descuento DECIMAL(10,2) NOT NULL,
        subtotal_neto DECIMAL(10,2) NOT NULL,
        igv DECIMAL(10,2) NOT NULL,
        total DECIMAL(10,2) NOT NULL,
        doc_receptor VARCHAR(20),
        razon_social VARCHAR(150),
        direccion_fiscal VARCHAR(150)
    );
    PRINT 'Tabla Comprobantes creada.';
END
GO
