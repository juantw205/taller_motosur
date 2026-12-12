package cl.duoc.taller_motosur.model;

public abstract class Vehiculo implements Mantenible {
    private int id;
    private String patente;
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private int kilometraje;
    private String estado;
    private Propietario propietario;

    protected Vehiculo() {
        this.estado = "Recibido";
    }

    public Vehiculo(String patente, String marca, String modelo,
                    int anioFabricacion, int kilometraje, Propietario propietario) {
        setPatente(patente);
        setMarca(marca);
        setModelo(modelo);
        setAnioFabricacion(anioFabricacion);
        setKilometraje(kilometraje);
        setEstado("Recibido");
        setPropietario(propietario);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        this.patente = patente;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        this.anioFabricacion = anioFabricacion;
    }

    public int getKilometraje() {
        return kilometraje;
    }

    public void setKilometraje(int kilometraje) {
        this.kilometraje = kilometraje;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Propietario getPropietario() {
        return propietario;
    }

    public void setPropietario(Propietario propietario) {
        this.propietario = propietario;
    }

    public abstract String getTipo();
}