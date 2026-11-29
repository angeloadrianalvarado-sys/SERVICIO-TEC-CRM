# SERVICIO-TEC-CRM

Sistema Integral de Gestión de Servicio Técnico y CRM en **Java 21** con interfaz gráfica **Swing**, principios completos de Programación Orientada a Objetos y persistencia en **Microsoft SQL Server** (con respaldo local automático si no hay SQL Server instalado).

## Estructura del Proyecto (`SERVICIO-TEC-CRM/`)

```text
SERVICIO-TEC-CRM/
├── config/db.properties              # Configuración portable de SQL Server
├── database/schema_sqlserver.sql     # Script DDL de las 8 tablas en ServicioTecCRM_DB
├── lib/mssql-jdbc-12.8.1.jre11.jar   # Driver JDBC incluido para ejecución portable
├── src/
│   ├── main/java/
│   │   ├── app/                      # Punto de entrada (Main) y menú consola alternativo
│   │   ├── database/                 # ConexionBD (Proxy), DatabaseInitializer, PersistenciaLocal y DAOs
│   │   ├── enums/                    # EstadoOrden, NivelCliente, MetodoPago, TipoComprobante
│   │   ├── interfaces/               # IValidable, ICalculable, IRepositorio<T>, INotificable
│   │   ├── modelo/                   # Persona, Cliente, Tecnico, Dispositivo, Laptop, Smartphone, OrdenServicio, Comprobante, etc.
│   │   ├── servicio/                 # ServicioTecnicoCRM (controlador y Stream API)
│   │   └── ui/                       # Interfaz gráfica Swing (theme, components, validation, views, MainWindow)
│   └── test/java/app/                # Suite de verificación integral (VerificacionIntegralTest)
├── Iniciar Sistema.bat               # Lanzador portable e instalador automático de BD (Windows)
├── nbactions.xml                     # Configuración Run/Debug para Apache NetBeans
└── pom.xml                           # Descriptor Maven (Java 21)
```

## Cómo Ejecutar

* **Opción 1 — Ejecución rápida portable (Windows):**  
  Haz doble clic en `SERVICIO-TEC-CRM/Iniciar Sistema.bat`. Detecta Java, compila si es necesario, inicializa SQL Server (`ServicioTecCRM_DB`) y abre la aplicación.
* **Opción 2 — Apache NetBeans / Maven:**  
  Abre `SERVICIO-TEC-CRM` en NetBeans, ejecuta **Clean and Build** y pulsa **Run Project (`F6`)**.
* **Opción 3 — Modo Consola clásico:**  
  Ejecuta `app.Main` pasando el argumento `--consola`.
