package interfaces;

import java.util.ArrayList;

public interface IRepositorio<T> {
    boolean insertar(T entidad);
    T buscarPorId(String id);
    ArrayList<T> listarTodos();
    boolean actualizar(T entidad);
    boolean eliminar(String id);
}
