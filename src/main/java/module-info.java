module cl.duoc.taller_motosur {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens cl.duoc.taller_motosur to javafx.fxml;
    exports cl.duoc.taller_motosur;
    exports cl.duoc.taller_motosur.app;
    opens cl.duoc.taller_motosur.app to javafx.fxml;
}