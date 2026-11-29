package database;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Properties;
import java.util.Set;

/**
 * Gestor portable de conexión a Microsoft SQL Server.
 * Lee config/db.properties si existe, soporta detección automática de puertos (1434/1433)
 * e instancias (por defecto o SQLEXPRESS) y reutiliza la conexión mediante Patrón Proxy.
 */
public class ConexionBD {

    private static final String RUTA_CONFIG = "config" + File.separator + "db.properties";

    private static String servidor = "127.0.0.1";
    private static int puertoActivo = 1434;
    private static String instancia = "";
    private static String baseDatos = "ServicioTecCRM_DB";
    private static String usuario = "sa";
    private static String clave = "sqldev";
    private static String claveActiva = "sqldev";

    private static Connection conexionReal = null;

    static {
        cargarConfiguracion();
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("  [ERROR JDBC] Controlador Microsoft SQL Server no encontrado: " + e.getMessage());
        }
    }

    public static synchronized void cargarConfiguracion() {
        File cfg = new File(RUTA_CONFIG);
        if (!cfg.exists()) return;
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(cfg)) {
            props.load(fis);
            servidor = props.getProperty("servidor", servidor).trim();
            String pStr = props.getProperty("puerto", String.valueOf(puertoActivo)).trim();
            if (!pStr.isEmpty()) {
                try {
                    puertoActivo = Integer.parseInt(pStr);
                } catch (NumberFormatException ignored) {}
            }
            instancia = props.getProperty("instancia", "").trim();
            baseDatos = props.getProperty("baseDatos", baseDatos).trim();
            usuario = props.getProperty("usuario", usuario).trim();
            clave = props.getProperty("clave", clave);
            claveActiva = clave;
        } catch (IOException ignored) {
        }
    }

    public static synchronized boolean guardarConfiguracion(String nuevoServidor, int nuevoPuerto,
                                                            String nuevaInstancia, String nuevaBD,
                                                            String nuevoUsuario, String nuevaClave) {
        servidor = (nuevoServidor == null || nuevoServidor.isBlank()) ? "127.0.0.1" : nuevoServidor.trim();
        puertoActivo = (nuevoPuerto > 0) ? nuevoPuerto : 1434;
        instancia = (nuevaInstancia == null) ? "" : nuevaInstancia.trim();
        baseDatos = (nuevaBD == null || nuevaBD.isBlank()) ? "ServicioTecCRM_DB" : nuevaBD.trim();
        usuario = (nuevoUsuario == null || nuevoUsuario.isBlank()) ? "sa" : nuevoUsuario.trim();
        clave = (nuevaClave == null) ? "" : nuevaClave;
        claveActiva = clave;
        cerrarConexionReal();

        Properties props = new Properties();
        props.setProperty("servidor", servidor);
        props.setProperty("puerto", String.valueOf(puertoActivo));
        props.setProperty("instancia", instancia);
        props.setProperty("baseDatos", baseDatos);
        props.setProperty("usuario", usuario);
        props.setProperty("clave", clave);

        try {
            File cfg = new File(RUTA_CONFIG);
            File parent = cfg.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            try (FileOutputStream fos = new FileOutputStream(cfg)) {
                props.store(fos, "Configuracion Portable SERVICIO-TEC CRM");
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static String construirUrl(String host, int puerto, String inst, String db) {
        String target = (inst != null && !inst.isEmpty())
                ? String.format("%s\\%s", host, inst)
                : String.format("%s:%d", host, puerto);
        return String.format(
                "jdbc:sqlserver://%s;databaseName=%s;encrypt=true;trustServerCertificate=true;loginTimeout=3;",
                target, db
        );
    }

    private static ArrayList<String> generarUrlsCandidatas(String db) {
        Set<String> urls = new LinkedHashSet<>();
        urls.add(construirUrl(servidor, puertoActivo, instancia, db));
        urls.add(construirUrl(servidor, 1434, "", db));
        urls.add(construirUrl(servidor, 1433, "", db));
        urls.add(construirUrl("127.0.0.1", 1434, "", db));
        urls.add(construirUrl("127.0.0.1", 1433, "", db));
        urls.add(construirUrl("localhost", 0, "SQLEXPRESS", db));
        return new ArrayList<>(urls);
    }

    private static ArrayList<String> generarClavesCandidatas() {
        Set<String> keys = new LinkedHashSet<>();
        keys.add(claveActiva);
        keys.add(clave);
        keys.add("sqldev");
        keys.add("SQLDev");
        return new ArrayList<>(keys);
    }

    private static synchronized Connection abrirConexionFisica() throws SQLException {
        SQLException ultimoError = null;
        // 1. Intento rápido con configuración activa
        try {
            return DriverManager.getConnection(construirUrl(servidor, puertoActivo, instancia, baseDatos), usuario, claveActiva);
        } catch (SQLException e) {
            ultimoError = e;
        }

        // 2. Descubrimiento automático portable (puertos, SQLEXPRESS y claves)
        for (String url : generarUrlsCandidatas(baseDatos)) {
            for (String pass : generarClavesCandidatas()) {
                try {
                    Connection c = DriverManager.getConnection(url, usuario, pass);
                    claveActiva = pass;
                    if (url.contains(":1433")) puertoActivo = 1433;
                    else if (url.contains(":1434")) puertoActivo = 1434;
                    if (url.contains("SQLEXPRESS")) instancia = "SQLEXPRESS";
                    return c;
                } catch (SQLException e) {
                    ultimoError = e;
                }
            }
        }
        throw (ultimoError != null) ? ultimoError : new SQLException("No se pudo conectar a SQL Server.");
    }

    public static synchronized Connection obtenerConexion() throws SQLException {
        if (conexionReal == null || conexionReal.isClosed()) {
            conexionReal = abrirConexionFisica();
        }

        return (Connection) Proxy.newProxyInstance(
                ConexionBD.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("close".equals(name)) {
                        return null;
                    }
                    if ("isClosed".equals(name)) {
                        return conexionReal == null || conexionReal.isClosed();
                    }
                    return method.invoke(conexionReal, args);
                }
        );
    }

    public static Connection obtenerConexionMaster() throws SQLException {
        SQLException ultimoError = null;
        for (String url : generarUrlsCandidatas("master")) {
            for (String pass : generarClavesCandidatas()) {
                try {
                    return DriverManager.getConnection(url, usuario, pass);
                } catch (SQLException e) {
                    ultimoError = e;
                }
            }
        }
        throw (ultimoError != null) ? ultimoError : new SQLException("No se pudo conectar a master en SQL Server.");
    }

    public static boolean probarConexion() {
        try (Connection con = obtenerConexion()) {
            return con != null && !con.isClosed();
        } catch (SQLException e) {
            System.err.println("  [AVISO CONEXION SQL SERVER] " + e.getMessage());
            return false;
        }
    }

    public static synchronized void cerrarConexionReal() {
        if (conexionReal != null) {
            try {
                if (!conexionReal.isClosed()) {
                    conexionReal.close();
                }
            } catch (SQLException ignored) {
            }
            conexionReal = null;
        }
    }

    public static String getUsuario() { return usuario; }
    public static String getBaseDatos() { return baseDatos; }
    public static String getServidor() { return servidor; }
    public static String getInstancia() { return instancia; }
    public static int getPuertoActivo() { return puertoActivo; }
}
