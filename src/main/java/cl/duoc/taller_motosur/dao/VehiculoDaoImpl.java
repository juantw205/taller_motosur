package cl.duoc.taller_motosur.dao;

import cl.duoc.taller_motosur.conexion.Conexion;
import cl.duoc.taller_motosur.model.Auto;
import cl.duoc.taller_motosur.model.Camion;
import cl.duoc.taller_motosur.model.Motocicleta;
import cl.duoc.taller_motosur.model.Propietario;
import cl.duoc.taller_motosur.model.Vehiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDaoImpl implements VehiculoDao {

    @Override
    public void guardar(Vehiculo vehiculo) {
        String sql = """
                INSERT INTO vehiculo (
                    tipo, patente, marca, modelo, anio_fabricacion, kilometraje, estado,
                    rut_propietario, nombre_propietario, telefono_propietario,
                    cantidad_puertas, combustible, cilindrada, tipo_uso,
                    capacidad_carga, cantidad_ejes
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            rellenarSentencia(sentencia, vehiculo);
            sentencia.execute();
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo guardar el vehículo: " + e.getMessage());
        }
    }

    @Override
    public List<Vehiculo> listar() {
        String sql = """
                SELECT id, tipo, patente, marca, modelo, anio_fabricacion, kilometraje, estado,
                       rut_propietario, nombre_propietario, telefono_propietario,
                       cantidad_puertas, combustible, cilindrada, tipo_uso,
                       capacidad_carga, cantidad_ejes
                FROM vehiculo
                ORDER BY tipo, id
                """;

        List<Vehiculo> vehiculos = new ArrayList<>();

        try (Connection conn = Conexion.conectar();
             PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            while (resultado.next()) {
                vehiculos.add(leerVehiculo(resultado));
            }

            return vehiculos;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo cargar el registro de vehículos.");
        }
    }

    @Override
    public boolean actualizar(int id, Vehiculo vehiculo) {
        String sql = """
                UPDATE vehiculo
                SET tipo = ?, patente = ?, marca = ?, modelo = ?,
                    anio_fabricacion = ?, kilometraje = ?, estado = ?,
                    rut_propietario = ?, nombre_propietario = ?, telefono_propietario = ?,
                    cantidad_puertas = ?, combustible = ?, cilindrada = ?, tipo_uso = ?,
                    capacidad_carga = ?, cantidad_ejes = ?
                WHERE id = ?
                """;

        try (Connection conn = Conexion.conectar();
             PreparedStatement sentencia = conn.prepareStatement(sql)) {

            rellenarSentencia(sentencia, vehiculo);
            sentencia.setInt(17, id);

            return sentencia.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el vehículo: " + e.getMessage());
        }
    }

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM vehiculo WHERE id = ?";

        try (Connection conn = Conexion.conectar();
             PreparedStatement sentencia = conn.prepareStatement(sql)) {

            sentencia.setInt(1, id);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar el vehículo: " + e.getMessage());
        }
    }

    private void rellenarSentencia(PreparedStatement sentencia, Vehiculo vehiculo) throws SQLException {
        Propietario prop = vehiculo.getPropietario();

        sentencia.setString(1, vehiculo.getTipo());
        sentencia.setString(2, vehiculo.getPatente());
        sentencia.setString(3, vehiculo.getMarca());
        sentencia.setString(4, vehiculo.getModelo());
        sentencia.setInt(5, vehiculo.getAnioFabricacion());
        sentencia.setInt(6, vehiculo.getKilometraje());
        sentencia.setString(7, vehiculo.getEstado());
        sentencia.setString(8, prop != null ? prop.getRut() : "");
        sentencia.setString(9, prop != null ? prop.getNombreCompleto() : "");
        sentencia.setString(10, prop != null ? prop.getTelefono() : "");

        if (vehiculo instanceof Auto auto) {
            sentencia.setInt(11, auto.getCantidadPuertas());
            sentencia.setString(12, auto.getCombustible());
            sentencia.setNull(13, Types.INTEGER);
            sentencia.setNull(14, Types.VARCHAR);
            sentencia.setNull(15, Types.DOUBLE);
            sentencia.setNull(16, Types.INTEGER);
        } else if (vehiculo instanceof Motocicleta moto) {
            sentencia.setNull(11, Types.INTEGER);
            sentencia.setNull(12, Types.VARCHAR);
            sentencia.setInt(13, moto.getCilindrada());
            sentencia.setString(14, moto.getTipoUso());
            sentencia.setNull(15, Types.DOUBLE);
            sentencia.setNull(16, Types.INTEGER);
        } else if (vehiculo instanceof Camion camion) {
            sentencia.setNull(11, Types.INTEGER);
            sentencia.setNull(12, Types.VARCHAR);
            sentencia.setNull(13, Types.INTEGER);
            sentencia.setNull(14, Types.VARCHAR);
            sentencia.setDouble(15, camion.getCapacidadCarga());
            sentencia.setInt(16, camion.getCantidadEjes());
        } else {
            throw new IllegalArgumentException("Tipo de vehículo desconocido.");
        }
    }

    public Vehiculo leerVehiculo(ResultSet resultado) throws SQLException {
        String tipo = resultado.getString("tipo");
        String patente = resultado.getString("patente");
        String marca = resultado.getString("marca");
        String modelo = resultado.getString("modelo");
        int anio = resultado.getInt("anio_fabricacion");
        int km = resultado.getInt("kilometraje");
        String estado = resultado.getString("estado");

        Propietario propietario = new Propietario(
                resultado.getString("rut_propietario"),
                resultado.getString("nombre_propietario"),
                resultado.getString("telefono_propietario")
        );

        Vehiculo vehiculo;
        if ("Auto".equalsIgnoreCase(tipo)) {
            vehiculo = new Auto(
                    patente, marca, modelo, anio, km, propietario,
                    resultado.getInt("cantidad_puertas"),
                    resultado.getString("combustible")
            );
        } else if ("Motocicleta".equalsIgnoreCase(tipo)) {
            vehiculo = new Motocicleta(
                    patente, marca, modelo, anio, km, propietario,
                    resultado.getInt("cilindrada"),
                    resultado.getString("tipo_uso")
            );
        } else if ("Camión".equalsIgnoreCase(tipo) || "Camion".equalsIgnoreCase(tipo)) {
            vehiculo = new Camion(
                    patente, marca, modelo, anio, km, propietario,
                    resultado.getDouble("capacidad_carga"),
                    resultado.getInt("cantidad_ejes")
            );
        } else {
            throw new IllegalStateException("Tipo de vehículo no soportado en BD: " + tipo);
        }

        vehiculo.setId(resultado.getInt("id"));
        vehiculo.setEstado(estado);
        return vehiculo;
    }
}