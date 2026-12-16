package cl.duoc.taller_motosur.service;

import cl.duoc.taller_motosur.model.Auto;
import cl.duoc.taller_motosur.model.Camion;
import cl.duoc.taller_motosur.model.Motocicleta;
import cl.duoc.taller_motosur.model.Propietario;
import cl.duoc.taller_motosur.model.Vehiculo;
import cl.duoc.taller_motosur.repository.VehiculoRepository;

import java.time.LocalDate;
import java.util.List;

public class VehiculoService {
    public static final int MAX_VEHICULOS_POR_PROPIETARIO = 3;

    private final VehiculoRepository repository = new VehiculoRepository();

    private static final List<String> ESTADOS_VALIDOS = List.of("Recibido", "En reparación", "Listo", "Entregado");
    private static final List<String> COMBUSTIBLES_VALIDOS = List.of("bencina", "diésel", "eléctrico");
    private static final List<String> USOS_VALIDOS = List.of("urbana", "deportiva", "todoterreno");

    public void agregar(String tipo, String patente, String marca, String modelo,
                        String anioTexto, String kmTexto, String estado,
                        String rutProp, String nombreProp, String telefonoProp,
                        String puertasTexto, String combustible,
                        String cilindradaTexto, String tipoUso,
                        String cargaTexto, String ejesTexto) {

        Vehiculo vehiculo = construirYValidar(
                tipo, patente, marca, modelo, anioTexto, kmTexto, estado,
                rutProp, nombreProp, telefonoProp,
                puertasTexto, combustible, cilindradaTexto, tipoUso, cargaTexto, ejesTexto
        );

        List<Vehiculo> actuales = repository.listar();

        String patenteNormalizada = vehiculo.getPatente();
        boolean existePatente = actuales.stream()
                .anyMatch(v -> v.getPatente().equalsIgnoreCase(patenteNormalizada));
        if (existePatente) {
            throw new IllegalArgumentException("Ya existe un vehículo registrado con la patente " + patenteNormalizada + ".");
        }

        String rutNormalizado = normalizarRut(rutProp);
        long cantidadPorPropietario = actuales.stream()
                .filter(v -> v.getPropietario() != null && normalizarRut(v.getPropietario().getRut()).equals(rutNormalizado))
                .count();

        if (cantidadPorPropietario >= MAX_VEHICULOS_POR_PROPIETARIO) {
            throw new IllegalArgumentException(
                    "Límite alcanzado: el propietario con RUT " + rutProp.trim() + " ya tiene el máximo de "
                            + MAX_VEHICULOS_POR_PROPIETARIO + " vehículos registrados."
            );
        }

        repository.guardar(vehiculo);
    }

    public List<Vehiculo> listar() {
        return repository.listar();
    }

    public int calcularTotalRegistros(List<Vehiculo> lista) {
        return lista == null ? 0 : lista.size();
    }

    public int calcularSumaCostosMantencion(List<Vehiculo> lista) {
        if (lista == null || lista.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (Vehiculo v : lista) {
            total += v.calcularCostoMantencion();
        }
        return total;
    }

    public boolean actualizar(int id, String patenteOriginal, String tipo, String patente,
                              String marca, String modelo, String anioTexto, String kmTexto, String estado,
                              String rutProp, String nombreProp, String telefonoProp,
                              String puertasTexto, String combustible,
                              String cilindradaTexto, String tipoUso,
                              String cargaTexto, String ejesTexto) {

        if (patente == null || !patente.trim().equalsIgnoreCase(patenteOriginal)) {
            throw new IllegalArgumentException("La patente de un vehículo registrado no puede modificarse.");
        }

        Vehiculo vehiculo = construirYValidar(
                tipo, patenteOriginal, marca, modelo, anioTexto, kmTexto, estado,
                rutProp, nombreProp, telefonoProp,
                puertasTexto, combustible, cilindradaTexto, tipoUso, cargaTexto, ejesTexto
        );

        String rutNormalizado = normalizarRut(rutProp);
        long cantidadPorPropietario = repository.listar().stream()
                .filter(v -> v.getId() != id)
                .filter(v -> v.getPropietario() != null && normalizarRut(v.getPropietario().getRut()).equals(rutNormalizado))
                .count();

        if (cantidadPorPropietario >= MAX_VEHICULOS_POR_PROPIETARIO) {
            throw new IllegalArgumentException(
                    "Límite alcanzado: el propietario con RUT " + rutProp.trim() + " ya tiene el máximo de "
                            + MAX_VEHICULOS_POR_PROPIETARIO + " vehículos registrados."
            );
        }

        return repository.actualizar(id, vehiculo);
    }

    public boolean eliminar(int id) {
        if (id > 0) {
            return repository.eliminar(id);
        }
        return false;
    }

    private String normalizarRut(String rut) {
        if (rut == null) {
            return "";
        }
        return rut.replace(".", "").replace("-", "").trim().toUpperCase();
    }

    private Vehiculo construirYValidar(String tipo, String patente, String marca, String modelo,
                                       String anioTexto, String kmTexto, String estado,
                                       String rutProp, String nombreProp, String telefonoProp,
                                       String puertasTexto, String combustible,
                                       String cilindradaTexto, String tipoUso,
                                       String cargaTexto, String ejesTexto) {

        if (tipo == null || (!tipo.trim().equalsIgnoreCase("Auto")
                && !tipo.trim().equalsIgnoreCase("Motocicleta")
                && !tipo.trim().equalsIgnoreCase("Camión")
                && !tipo.trim().equalsIgnoreCase("Camion"))) {
            throw new IllegalArgumentException("Seleccione un tipo de vehículo: Auto, Motocicleta o Camión.");
        }

        if (patente == null || patente.trim().isEmpty()) {
            throw new IllegalArgumentException("La patente es obligatoria.");
        }
        String patenteLimpia = patente.trim().toUpperCase();

        if (tipo.trim().equalsIgnoreCase("Auto") || tipo.trim().equalsIgnoreCase("Camión") || tipo.trim().equalsIgnoreCase("Camion")) {
            if (!patenteLimpia.matches("([A-Z]{4}\\d{2}|[A-Z]{2}\\d{4})")) {
                throw new IllegalArgumentException("La patente de un " + tipo.trim() + " debe tener 4 letras y 2 dígitos (como BCDF12) o 2 letras y 4 dígitos (como AB1234).");
            }
        } else {
            if (!patenteLimpia.matches("[A-Z]{3}\\d{2}")) {
                throw new IllegalArgumentException("La patente de una motocicleta debe tener tres letras y dos dígitos, como BCD12.");
            }
        }

        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca del vehículo es obligatoria.");
        }
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo del vehículo es obligatorio.");
        }
        if (anioTexto == null || anioTexto.trim().isEmpty() || kmTexto == null || kmTexto.trim().isEmpty()) {
            throw new IllegalArgumentException("El año de fabricación y el kilometraje son obligatorios.");
        }

        int anio;
        int kilometraje;
        try {
            anio = Integer.parseInt(anioTexto.trim());
            kilometraje = Integer.parseInt(kmTexto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingrese un año de fabricación y un kilometraje numéricos enteros.");
        }

        int anioActual = LocalDate.now().getYear();
        if (anio < 1980 || anio > anioActual) {
            throw new IllegalArgumentException("El año de fabricación debe estar entre 1980 y " + anioActual + ".");
        }
        if (kilometraje < 0) {
            throw new IllegalArgumentException("El kilometraje debe ser mayor o igual a 0.");
        }

        String estadoFinal = (estado == null || estado.trim().isEmpty()) ? "Recibido" : estado.trim();
        boolean estadoValido = ESTADOS_VALIDOS.stream().anyMatch(e -> e.equalsIgnoreCase(estadoFinal));
        if (!estadoValido) {
            throw new IllegalArgumentException("Seleccione un estado válido: Recibido, En reparación, Listo o Entregado.");
        }

        if (rutProp == null || rutProp.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT del propietario es obligatorio.");
        }
        if (nombreProp == null || nombreProp.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del propietario es obligatorio.");
        }
        if (telefonoProp == null || !telefonoProp.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono del propietario es obligatorio y debe tener 9 dígitos numéricos.");
        }

        Propietario propietario = new Propietario(rutProp.trim(), nombreProp.trim(), telefonoProp.trim());

        Vehiculo vehiculo;
        if (tipo.trim().equalsIgnoreCase("Auto")) {
            if (puertasTexto == null || puertasTexto.trim().isEmpty()) {
                throw new IllegalArgumentException("La cantidad de puertas es obligatoria para un Auto.");
            }
            int puertas;
            try {
                puertas = Integer.parseInt(puertasTexto.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("La cantidad de puertas debe ser un número entero entre 2 y 5.");
            }
            if (puertas < 2 || puertas > 5) {
                throw new IllegalArgumentException("La cantidad de puertas debe estar entre 2 y 5.");
            }
            if (combustible == null || !COMBUSTIBLES_VALIDOS.contains(combustible.trim().toLowerCase())) {
                throw new IllegalArgumentException("Seleccione un tipo de combustible válido: bencina, diésel o eléctrico.");
            }
            vehiculo = new Auto(patenteLimpia, marca.trim(), modelo.trim(), anio, kilometraje, propietario, puertas, combustible.trim());

        } else if (tipo.trim().equalsIgnoreCase("Motocicleta")) {
            if (cilindradaTexto == null || cilindradaTexto.trim().isEmpty()) {
                throw new IllegalArgumentException("La cilindrada es obligatoria para una Motocicleta.");
            }
            int cilindrada;
            try {
                cilindrada = Integer.parseInt(cilindradaTexto.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("La cilindrada debe ser un número entero entre 50 y 2000 cc.");
            }
            if (cilindrada < 50 || cilindrada > 2000) {
                throw new IllegalArgumentException("La cilindrada debe estar entre 50 y 2000 cc.");
            }
            if (tipoUso == null || !USOS_VALIDOS.contains(tipoUso.trim().toLowerCase())) {
                throw new IllegalArgumentException("Seleccione un tipo de uso válido: urbana, deportiva o todoterreno.");
            }
            vehiculo = new Motocicleta(patenteLimpia, marca.trim(), modelo.trim(), anio, kilometraje, propietario, cilindrada, tipoUso.trim());

        } else {
            if (cargaTexto == null || cargaTexto.trim().isEmpty() || ejesTexto == null || ejesTexto.trim().isEmpty()) {
                throw new IllegalArgumentException("La capacidad de carga y la cantidad de ejes son obligatorias para un Camión.");
            }
            double carga;
            int ejes;
            try {
                carga = Double.parseDouble(cargaTexto.trim().replace(',', '.'));
                ejes = Integer.parseInt(ejesTexto.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Ingrese una capacidad de carga numérica y una cantidad de ejes entera.");
            }
            if (!Double.isFinite(carga) || carga <= 0 || carga > 45) {
                throw new IllegalArgumentException("La capacidad de carga debe ser mayor que 0 y hasta 45 toneladas.");
            }
            if (ejes < 2 || ejes > 9) {
                throw new IllegalArgumentException("La cantidad de ejes debe estar entre 2 y 9.");
            }
            vehiculo = new Camion(patenteLimpia, marca.trim(), modelo.trim(), anio, kilometraje, propietario, carga, ejes);
        }

        vehiculo.setEstado(estadoFinal);
        return vehiculo;
    }
}