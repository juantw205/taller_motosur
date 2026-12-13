package cl.duoc.taller_motosur.model;


public class Camion extends Vehiculo {
    private double capacidadCarga;
    private int cantidadEjes;

    public Camion() {
    }

    public Camion(String patente, String marca, String modelo, int anioFabricacion,
                  int kilometraje, Propietario propietario, double capacidadCarga, int cantidadEjes) {
        super(patente, marca, modelo, anioFabricacion, kilometraje, propietario);
        setCapacidadCarga(capacidadCarga);
        setCantidadEjes(cantidadEjes);
    }

    public double getCapacidadCarga() { return capacidadCarga; }
    public void setCapacidadCarga(double capacidadCarga) { this.capacidadCarga = capacidadCarga; }

    public int getCantidadEjes() { return cantidadEjes; }
    public void setCantidadEjes(int cantidadEjes) { this.cantidadEjes = cantidadEjes; }

    @Override
    public int calcularCostoMantencion() {
        return 80000 + (15000 * cantidadEjes);
    }

    @Override
    public String getTipo() { return "Camión"; }
}