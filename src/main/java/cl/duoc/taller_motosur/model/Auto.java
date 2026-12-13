package cl.duoc.taller_motosur.model;

public class Auto extends Vehiculo {
    private int cantidadPuertas;
    private String combustible;

    public Auto() {
    }

    public Auto(String patente, String marca, String modelo, int anioFabricacion,
                int kilometraje, Propietario propietario, int cantidadPuertas, String combustible) {
        super(patente, marca, modelo, anioFabricacion, kilometraje, propietario);
        setCantidadPuertas(cantidadPuertas);
        setCombustible(combustible);
    }

    public int getCantidadPuertas() {
        return cantidadPuertas;
    }

    public void setCantidadPuertas(int cantidadPuertas) {
        this.cantidadPuertas = cantidadPuertas;
    }

    public String getCombustible() {
        return combustible;
    }

    public void setCombustible(String combustible) {
        this.combustible = combustible;
    }

    @Override
    public int calcularCostoMantencion() {
        int costo = 45000;
        if ("diésel".equalsIgnoreCase(combustible) || "diesel".equalsIgnoreCase(combustible)) {
            costo += 12000;
        } else if ("eléctrico".equalsIgnoreCase(combustible) || "electrico".equalsIgnoreCase(combustible)) {
            costo -= 10000;
        }
        return costo;
    }

    @Override
    public String getTipo() {
        return "Auto";
    }
}