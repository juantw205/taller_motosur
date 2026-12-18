package cl.duoc.taller_motosur.controller;

import cl.duoc.taller_motosur.model.Auto;
import cl.duoc.taller_motosur.model.Camion;
import cl.duoc.taller_motosur.model.Motocicleta;
import cl.duoc.taller_motosur.model.Vehiculo;
import cl.duoc.taller_motosur.service.VehiculoService;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.ArrayList;
import java.util.List;

public class MainController {
    @FXML private ComboBox<String> tipoCombo, estadoCombo, combustibleCombo, tipoUsoCombo;
    @FXML private TextField patenteField, marcaField, modeloField, anioField, kilometrajeField;
    @FXML private TextField rutField, nombrePropField, telefonoField;
    @FXML private TextField puertasField, cilindradaField, cargaField, ejesField;

    @FXML private GridPane autoCampos, motoCampos, camionCampos;

    @FXML private TableView<Vehiculo> vehiculosTable;
    @FXML private TableColumn<Vehiculo, String> tipoColumn, patenteColumn, marcaColumn, modeloColumn, estadoColumn, propietarioColumn;
    @FXML private TableColumn<Vehiculo, Integer> anioColumn, costoColumn;

    @FXML private Button actualizarButton;
    @FXML private ToggleButton ocultarFinalizadosToggle;
    @FXML private Label totalRegistrosLabel, sumaCostosLabel, mensajeLabel;

    private final VehiculoService service = new VehiculoService();
    private final ObservableList<Vehiculo> vehiculos = FXCollections.observableArrayList();
    private final List<Vehiculo> vehiculosCargados = new ArrayList<>();

    @FXML
    private void initialize() {
        tipoCombo.getItems().setAll("Auto", "Motocicleta", "Camión");
        estadoCombo.getItems().setAll("Recibido", "En reparación", "Listo", "Entregado");
        estadoCombo.setValue("Recibido");
        combustibleCombo.getItems().setAll("bencina", "diésel", "eléctrico");
        tipoUsoCombo.getItems().setAll("urbana", "deportiva", "todoterreno");

        autoCampos.visibleProperty().bind(tipoCombo.valueProperty().isEqualTo("Auto"));
        autoCampos.managedProperty().bind(autoCampos.visibleProperty());

        motoCampos.visibleProperty().bind(tipoCombo.valueProperty().isEqualTo("Motocicleta"));
        motoCampos.managedProperty().bind(motoCampos.visibleProperty());

        camionCampos.visibleProperty().bind(tipoCombo.valueProperty().isEqualTo("Camión"));
        camionCampos.managedProperty().bind(camionCampos.visibleProperty());

        tipoColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getTipo()));
        patenteColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getPatente()));
        marcaColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getMarca()));
        modeloColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getModelo()));
        anioColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getAnioFabricacion()));
        estadoColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getEstado()));
        propietarioColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                c.getValue().getPropietario() != null ? c.getValue().getPropietario().getNombreCompleto() : ""
        ));
        costoColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().calcularCostoMantencion()));

        vehiculosTable.setItems(vehiculos);

        var seleccion = vehiculosTable.getSelectionModel().selectedItemProperty();
        actualizarButton.disableProperty().bind(seleccion.isNull());

        seleccion.addListener((observable, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarDatos(seleccionado);
            }
        });

        listar();
    }

    private void actualizarResumen() {
        int totalRegistros = service.calcularTotalRegistros(vehiculos);
        int sumaCostos = service.calcularSumaCostosMantencion(vehiculos);
        totalRegistrosLabel.setText("Total de registros: " + totalRegistros);
        sumaCostosLabel.setText("Suma costos mantención: $" + sumaCostos);
    }

    private boolean esEstadoFinal(Vehiculo v) {
        if (v == null || v.getEstado() == null) {
            return false;
        }
        String ultimoEstado = estadoCombo != null && !estadoCombo.getItems().isEmpty()
                ? estadoCombo.getItems().get(estadoCombo.getItems().size() - 1)
                : "Entregado";
        return v.getEstado().trim().equalsIgnoreCase(ultimoEstado);
    }

    @FXML
    private void toggleOcultarFinalizados() {
        aplicarFiltroYRefrescar();
    }

    private void aplicarFiltroYRefrescar() {
        boolean ocultar = ocultarFinalizadosToggle != null && ocultarFinalizadosToggle.isSelected();
        List<Vehiculo> visibles = ocultar
                ? vehiculosCargados.stream().filter(v -> !esEstadoFinal(v)).toList()
                : new ArrayList<>(vehiculosCargados);
        vehiculos.setAll(visibles);
        actualizarResumen();
    }

    private void cargarDesdeServicio() {
        vehiculosCargados.clear();
        vehiculosCargados.addAll(service.listar());
        aplicarFiltroYRefrescar();
    }


    private void cargarDatos(Vehiculo seleccionado) {
        tipoCombo.setValue(seleccionado.getTipo());
        patenteField.setText(seleccionado.getPatente());
        patenteField.setDisable(true);
        marcaField.setText(seleccionado.getMarca());
        modeloField.setText(seleccionado.getModelo());
        anioField.setText(Integer.toString(seleccionado.getAnioFabricacion()));
        kilometrajeField.setText(Integer.toString(seleccionado.getKilometraje()));
        estadoCombo.setValue(seleccionado.getEstado());

        if (seleccionado.getPropietario() != null) {
            rutField.setText(seleccionado.getPropietario().getRut());
            nombrePropField.setText(seleccionado.getPropietario().getNombreCompleto());
            telefonoField.setText(seleccionado.getPropietario().getTelefono());
        }

        if (seleccionado instanceof Auto auto) {
            puertasField.setText(Integer.toString(auto.getCantidadPuertas()));
            combustibleCombo.setValue(auto.getCombustible());
        } else if (seleccionado instanceof Motocicleta moto) {
            cilindradaField.setText(Integer.toString(moto.getCilindrada()));
            tipoUsoCombo.setValue(moto.getTipoUso());
        } else if (seleccionado instanceof Camion camion) {
            cargaField.setText(Double.toString(camion.getCapacidadCarga()));
            ejesField.setText(Integer.toString(camion.getCantidadEjes()));
        }
    }

    @FXML
    private void agregar() {
        try {
            service.agregar(
                    tipoCombo.getValue(),
                    patenteField.getText(),
                    marcaField.getText(),
                    modeloField.getText(),
                    anioField.getText(),
                    kilometrajeField.getText(),
                    estadoCombo.getValue(),
                    rutField.getText(),
                    nombrePropField.getText(),
                    telefonoField.getText(),
                    puertasField.getText(),
                    combustibleCombo.getValue(),
                    cilindradaField.getText(),
                    tipoUsoCombo.getValue(),
                    cargaField.getText(),
                    ejesField.getText()
            );
            cargarDesdeServicio();
            limpiar();
            mensajeLabel.setText("Vehículo registrado correctamente.");
        } catch (RuntimeException e) {
            mensajeLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void listar() {
        try {
            cargarDesdeServicio();
            mensajeLabel.setText("Registro de vehículos cargado.");
        } catch (RuntimeException e) {
            actualizarResumen();
            mensajeLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void actualizar() {
        Vehiculo seleccionado = vehiculosTable.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }

        try {
            service.actualizar(
                    seleccionado.getId(),
                    seleccionado.getPatente(),
                    tipoCombo.getValue(),
                    patenteField.getText(),
                    marcaField.getText(),
                    modeloField.getText(),
                    anioField.getText(),
                    kilometrajeField.getText(),
                    estadoCombo.getValue(),
                    rutField.getText(),
                    nombrePropField.getText(),
                    telefonoField.getText(),
                    puertasField.getText(),
                    combustibleCombo.getValue(),
                    cilindradaField.getText(),
                    tipoUsoCombo.getValue(),
                    cargaField.getText(),
                    ejesField.getText()
            );
            cargarDesdeServicio();
            limpiar();
            mensajeLabel.setText("Vehículo actualizado correctamente.");
        } catch (RuntimeException e) {
            mensajeLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        Vehiculo seleccionado = vehiculosTable.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mensajeLabel.setText("Seleccione un vehículo de la tabla para eliminar.");
            return;
        }
        try {
            service.eliminar(seleccionado.getId());
            cargarDesdeServicio();
            limpiar();
            mensajeLabel.setText("Vehículo eliminado correctamente.");
        } catch (RuntimeException e) {
            mensajeLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void limpiar() {
        vehiculosTable.getSelectionModel().clearSelection();
        patenteField.setDisable(false);
        tipoCombo.setValue(null);
        patenteField.clear();
        marcaField.clear();
        modeloField.clear();
        anioField.clear();
        kilometrajeField.clear();
        estadoCombo.setValue("Recibido");
        rutField.clear();
        nombrePropField.clear();
        telefonoField.clear();
        puertasField.clear();
        combustibleCombo.setValue(null);
        cilindradaField.clear();
        tipoUsoCombo.setValue(null);
        cargaField.clear();
        ejesField.clear();
        actualizarResumen();
        mensajeLabel.setText("");
    }
}