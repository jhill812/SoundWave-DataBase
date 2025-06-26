module ser322group3.soundwave {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens ser322group3.soundwave to javafx.fxml;
    exports ser322group3.soundwave;
    exports ser322group3.soundwave.ui;
    opens ser322group3.soundwave.ui to javafx.fxml;
}