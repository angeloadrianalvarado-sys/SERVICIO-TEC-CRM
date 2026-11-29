package database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static boolean inicializarBaseDeDatos() {
        String dbName = ConexionBD.getBaseDatos().replaceAll("[^a-zA-Z0-9_]", "");
        if (dbName.isEmpty()) dbName = "ServicioTecCRM_DB";

        // 1. Verificar conexión directa primero; solo acudir a master si la BD aún no existe
        boolean bdAccesible = false;
        try (Connection testCon = ConexionBD.obtenerConexion()) {
            bdAccesible = (testCon != null && !testCon.isClosed());
        } catch (SQLException ignored) {
        }

        if (!bdAccesible) {
            try (Connection conMaster = ConexionBD.obtenerConexionMaster();
                 Statement stmt = conMaster.createStatement()) {
                stmt.executeUpdate("IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = '" + dbName + "') " +
                                   "BEGIN CREATE DATABASE [" + dbName + "]; END;");
            } catch (SQLException e) {
                System.err.println("  [AVISO DDL MASTER] " + e.getMessage());
            }
        }

        // 2. Crear tablas en ServicioTecCRM_DB
        try (Connection con = ConexionBD.obtenerConexion();
             Statement stmt = con.createStatement()) {

            // Tabla Clientes
            stmt.executeUpdate("""
                IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Clientes' AND xtype='U')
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
            """);

            // Tabla Tecnicos
            stmt.executeUpdate("""
                IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Tecnicos' AND xtype='U')
                CREATE TABLE Tecnicos (
                    id VARCHAR(20) PRIMARY KEY,
                    nombre VARCHAR(120) NOT NULL,
                    telefono VARCHAR(20),
                    email VARCHAR(100),
                    especialidad VARCHAR(100),
                    disponible BIT DEFAULT 1,
                    ordenes_atendidas INT DEFAULT 0
                );
            """);

            // Tabla Dispositivos
            stmt.executeUpdate("""
                IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Dispositivos' AND xtype='U')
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
            """);

            // Tabla Repuestos
            stmt.executeUpdate("""
                IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Repuestos' AND xtype='U')
                CREATE TABLE Repuestos (
                    codigo VARCHAR(30) PRIMARY KEY,
                    nombre VARCHAR(120) NOT NULL,
                    precio_unitario DECIMAL(10,2) NOT NULL,
                    stock INT NOT NULL,
                    stock_minimo INT DEFAULT 3
                );
            """);

            // Tabla Ordenes
            stmt.executeUpdate("""
                IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Ordenes' AND xtype='U')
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
            """);

            // Tabla DetallesOrden (Composición de Ordenes)
            stmt.executeUpdate("""
                IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='DetallesOrden' AND xtype='U')
                CREATE TABLE DetallesOrden (
                    id VARCHAR(40) PRIMARY KEY,
                    orden_codigo VARCHAR(30) REFERENCES Ordenes(codigo) ON DELETE CASCADE,
                    repuesto_codigo VARCHAR(30) REFERENCES Repuestos(codigo),
                    cantidad INT NOT NULL,
                    precio_aplicado DECIMAL(10,2) NOT NULL,
                    subtotal DECIMAL(10,2) NOT NULL
                );
            """);

            // Tabla HistorialOrden (Composición de Ordenes)
            stmt.executeUpdate("""
                IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='HistorialOrden' AND xtype='U')
                CREATE TABLE HistorialOrden (
                    id INT IDENTITY(1,1) PRIMARY KEY,
                    orden_codigo VARCHAR(30) REFERENCES Ordenes(codigo) ON DELETE CASCADE,
                    fecha_hora VARCHAR(30) NOT NULL,
                    estado VARCHAR(30) NOT NULL,
                    responsable VARCHAR(60),
                    observacion VARCHAR(255)
                );
            """);

            // Tabla Comprobantes
            stmt.executeUpdate("""
                IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Comprobantes' AND xtype='U')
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
            """);

            return true;
        } catch (SQLException e) {
            System.err.println("  [ERROR DDL SQL SERVER] " + e.getMessage());
            return false;
        }
    }
}
