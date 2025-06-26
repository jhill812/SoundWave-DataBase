module ser322group3.soundwave {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;

    opens ser322group3.soundwave to javafx.fxml;
    exports ser322group3.soundwave;
}