package cl.duoc.taller_motosur.repository;

import cl.duoc.taller_motosur.dao.VehiculoDao;
import cl.duoc.taller_motosur.dao.VehiculoDaoImpl;
import cl.duoc.taller_motosur.model.Vehiculo;
import java.util.List;

public class VehiculoRepository {
    private final VehiculoDao dao = new VehiculoDaoImpl();

    public void guardar(Vehiculo vehiculo) {
        dao.guardar(vehiculo);
    }

    public List<Vehiculo> listar() {
        return dao.listar();
    }

    public boolean actualizar(int id, Vehiculo vehiculo) {
        return dao.actualizar(id, vehiculo);
    }

    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }
}