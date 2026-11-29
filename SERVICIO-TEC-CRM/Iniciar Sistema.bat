@echo off
chcp 65001 > nul
setlocal EnableDelayedExpansion
title SERVICIO-TEC CRM - Lanzador e Instalador Portable
cd /d "%~dp0"

echo ============================================================================
echo        SERVICIO-TEC CRM - PREPARACION PORTABLE E INICIO AUTOMATICO
echo ============================================================================

:: ----------------------------------------------------------------------------
:: 1. BUSCAR JAVA (EN PATH O EN DIRECTORIOS ESTANDAR DE WINDOWS)
:: ----------------------------------------------------------------------------
where java > nul 2>&1
if errorlevel 1 (
    for %%D in (
        "C:\Program Files\Java"
        "C:\Program Files\Eclipse Adoptium"
        "C:\Program Files\Microsoft"
        "C:\Program Files\BellSoft"
        "C:\Program Files\Common Files\Oracle\Java\javapath"
    ) do (
        if exist "%%~D" (
            for /f "delims=" %%J in ('dir /b /s "%%~D\java.exe" 2^>nul') do (
                set "JAVA_BIN=%%~dpJ"
                set "PATH=!JAVA_BIN!;!PATH!"
                goto :java_found
            )
        )
    )
)
:java_found
where java > nul 2>&1
if errorlevel 1 (
    echo [ERROR] No se encontro Java instalado en este equipo.
    echo Por favor instale Java 17 o Java 21 LTS y vuelva a ejecutar este archivo.
    pause
    exit /b 1
)
echo [1/4] Java detectado correctamente.

:: ----------------------------------------------------------------------------
:: 2. VERIFICAR DRIVER JDBC PORTABLE Y COMPILAR SI ES NECESARIO
:: ----------------------------------------------------------------------------
set "JAR=%~dp0lib\mssql-jdbc-12.8.1.jre11.jar"
if not exist "%JAR%" (
    echo [AVISO] No se encontro %JAR%, buscando en cache local de Maven...
    if exist "%USERPROFILE%\.m2\repository\com\microsoft\sqlserver\mssql-jdbc\12.8.1.jre11\mssql-jdbc-12.8.1.jre11.jar" (
        if not exist "%~dp0lib" mkdir "%~dp0lib"
        copy /y "%USERPROFILE%\.m2\repository\com\microsoft\sqlserver\mssql-jdbc\12.8.1.jre11\mssql-jdbc-12.8.1.jre11.jar" "%JAR%" > nul
    )
)

if not exist "%~dp0target\classes\app\Main.class" (
    where javac > nul 2>&1
    if not errorlevel 1 (
        echo [2/4] Compilando codigo fuente Java en esta computadora...
        if not exist "%~dp0target\classes" mkdir "%~dp0target\classes"
        (for /r "src\main\java" %%F in (*.java) do @(
            set "FP=%%F"
            set "FP=!FP:%~dp0=!"
            set "FP=!FP:\=/!"
            echo "!FP!"
        )) > "%TEMP%\crm_sources.txt"
        javac -encoding UTF-8 -cp "%JAR%;%~dp0target\classes" -d "%~dp0target\classes" @"%TEMP%\crm_sources.txt"
        del "%TEMP%\crm_sources.txt" 2>nul
        if errorlevel 1 (
            echo [ERROR] Fallo la compilacion del proyecto.
            pause
            exit /b 1
        )
    ) else (
        echo [ERROR] No existe carpeta target\classes ni compilador javac.
        pause
        exit /b 1
    )
) else (
    echo [2/4] Binarios compilados y driver JDBC listos.
)

:: ----------------------------------------------------------------------------
:: 3. VERIFICAR E INSTALAR BASE DE DATOS SQL SERVER AUTOMATICAMENTE
:: ----------------------------------------------------------------------------
echo [3/4] Verificando servicio y base de datos SQL Server local...

for %%S in (MSSQLSERVER "MSSQL$SQLEXPRESS") do (
    sc query %%~S > nul 2>&1
    if not errorlevel 1 (
        sc query %%~S | findstr /I "STOPPED" > nul 2>&1
        if not errorlevel 1 (
            echo     - Iniciando servicio %%~S...
            net start %%~S > nul 2>&1
        )
    )
)

where sqlcmd > nul 2>&1
if not errorlevel 1 (
    set "SQL_TARGET="
    sqlcmd -S localhost -E -C -l 2 -Q "SELECT 1" > nul 2>&1
    if not errorlevel 1 (
        set "SQL_TARGET=localhost"
    ) else (
        sqlcmd -S localhost\SQLEXPRESS -E -C -l 2 -Q "SELECT 1" > nul 2>&1
        if not errorlevel 1 (
            set "SQL_TARGET=localhost\SQLEXPRESS"
        )
    )

    if defined SQL_TARGET (
        echo     - Instancia SQL Server detectada en !SQL_TARGET!. Verificando/instalando esquema...
        sqlcmd -S !SQL_TARGET! -E -C -Q "IF EXISTS (SELECT 1 FROM sys.sql_logins WHERE name='sa') BEGIN ALTER LOGIN [sa] ENABLE; ALTER LOGIN [sa] WITH PASSWORD = 'sqldev', CHECK_POLICY = OFF; END;" > nul 2>&1
        if exist "%~dp0database\schema_sqlserver.sql" (
            sqlcmd -S !SQL_TARGET! -E -C -i "%~dp0database\schema_sqlserver.sql" > nul 2>&1
        )
        if "!SQL_TARGET!"=="localhost\SQLEXPRESS" (
            if not exist "%~dp0config" mkdir "%~dp0config"
            (
                echo servidor=localhost
                echo puerto=1433
                echo instancia=SQLEXPRESS
                echo baseDatos=ServicioTecCRM_DB
                echo usuario=sa
                echo clave=sqldev
            ) > "%~dp0config\db.properties"
        )
        echo     - Base de datos ServicioTecCRM_DB instalada y lista.
    ) else (
        echo     - No se detecto instancia local con sqlcmd. Java intentara JDBC automatico o respaldo local portable.
    )
) else (
    echo     - sqlcmd no presente; Java inicializara la BD por JDBC o activara el respaldo local portable.
)

:: ----------------------------------------------------------------------------
:: 4. INICIAR APLICACION GRAFICA JAVA
:: ----------------------------------------------------------------------------
echo [4/4] Iniciando interfaz grafica SERVICIO-TEC CRM...
echo.
java -cp "%~dp0target\classes;%JAR%" app.Main
if errorlevel 1 (
    echo.
    echo [AVISO] La aplicacion termino con codigo de error %ERRORLEVEL%.
    pause
)
endlocal
