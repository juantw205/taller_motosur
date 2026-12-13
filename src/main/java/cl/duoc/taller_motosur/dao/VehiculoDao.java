package cl.duoc.taller_motosur.dao;

import cl.duoc.taller_motosur.model.Vehiculo;

import java.util.List;

public interface VehiculoDao {
    void guardar(Vehiculo vehiculo);
    List<Vehiculo> listar();
    boolean actualizar(int id, Vehiculo vehiculo);
    boolean eliminar(int id);
}