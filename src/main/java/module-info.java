module cl.duoc.taller_motosur {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;

    opens cl.duoc.taller_motosur to javafx.fxml;
    exports cl.duoc.taller_motosur;
}