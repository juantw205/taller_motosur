package cl.duoc.taller_motosur.app;

import cl.duoc.taller_motosur.conexion.Conexion;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;

public class App extends Application {

    private static final String VISTA_PRINCIPAL = "/cl/duoc/taller_motosur/view/main-view.fxml";

    @Override
    public void start(Stage stage) throws Exception {
        comprobarConexion();
        URL vista = App.class.getResource(VISTA_PRINCIPAL);
        if (vista == null) {
            throw new IllegalStateException("No se encontró la vista principal: " + VISTA_PRINCIPAL);
        }
        Parent root = FXMLLoader.load(vista);
        stage.setTitle("Taller Mecánico MotorSur");
        stage.setScene(new Scene(root));
        stage.show();
    }

    public void comprobarConexion() {
        try (Connection conexion = Conexion.conectar()) {
            if (conexion.isValid(2)) {
                System.out.println("Conectado a taller_motosur");
            } else {
                System.out.println("No se pudo conectar");
            }
        } catch (SQLException e) {
            System.out.println("Error al conectar: " + e.getMessage());
        }
    }
}