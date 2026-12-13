package cl.duoc.taller_motosur.model;

public class Motocicleta extends Vehiculo {
    private int cilindrada;
    private String tipoUso;

    public Motocicleta() {
    }

    public Motocicleta(String patente, String marca, String modelo, int anioFabricacion,
                       int kilometraje, Propietario propietario, int cilindrada, String tipoUso) {
        super(patente, marca, modelo, anioFabricacion, kilometraje, propietario);
        setCilindrada(cilindrada);
        setTipoUso(tipoUso);
    }

    public int getCilindrada() { return cilindrada; }
    public void setCilindrada(int cilindrada) { this.cilindrada = cilindrada; }

    public String getTipoUso() { return tipoUso; }
    public void setTipoUso(String tipoUso) { this.tipoUso = tipoUso; }

    @Override
    public int calcularCostoMantencion() {
        int costo = 28000;
        if (cilindrada > 250) {
            costo += 7000;
        }
        return costo;
    }

    @Override
    public String getTipo() { return "Motocicleta"; }

}

