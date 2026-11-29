package database;

import java.io.*;
import java.util.ArrayList;
import modelo.*;

/**
 * Respaldo local portable para garantizar la persistencia en cualquier computadora o laptop,
 * incluso si la máquina destino aún no cuenta con el motor Microsoft SQL Server instalado.
 */
public class PersistenciaLocal {

    private static final String RUTA_ARCHIVO = "data" + File.separator + "crm_backup.ser";

    public static class Snapshot implements Serializable {
        private static final long serialVersionUID = 1L;
        public final ArrayList<Cliente> clientes;
        public final ArrayList<Tecnico> tecnicos;
        public final ArrayList<Dispositivo> dispositivos;
        public final ArrayList<Repuesto> repuestos;
        public final ArrayList<OrdenServicio> ordenes;
        public final ArrayList<Comprobante> comprobantes;

        public Snapshot(ArrayList<Cliente> clientes, ArrayList<Tecnico> tecnicos,
                        ArrayList<Dispositivo> dispositivos, ArrayList<Repuesto> repuestos,
                        ArrayList<OrdenServicio> ordenes, ArrayList<Comprobante> comprobantes) {
            this.clientes = new ArrayList<>(clientes);
            this.tecnicos = new ArrayList<>(tecnicos);
            this.dispositivos = new ArrayList<>(dispositivos);
            this.repuestos = new ArrayList<>(repuestos);
            this.ordenes = new ArrayList<>(ordenes);
            this.comprobantes = new ArrayList<>(comprobantes);
        }
    }

    public static void guardar(Snapshot data) {
        try {
            File file = new File(RUTA_ARCHIVO);
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
                oos.writeObject(data);
            }
        } catch (IOException e) {
            System.err.println("  [AVISO RESPALDO LOCAL] No se pudo guardar respaldo: " + e.getMessage());
        }
    }

    public static Snapshot cargar() {
        File file = new File(RUTA_ARCHIVO);
        if (!file.exists()) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof Snapshot snap) {
                return snap;
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("  [AVISO RESPALDO LOCAL] No se pudo leer respaldo: " + e.getMessage());
        }
        return null;
    }

    public static boolean existeRespaldo() {
        return new File(RUTA_ARCHIVO).exists();
    }
}
