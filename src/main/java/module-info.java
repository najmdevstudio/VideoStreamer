module com.najmdevstudio {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.bytedeco.javacv;
    requires java.desktop;
    requires javafx.swing;

    opens com.najmdevstudio to javafx.fxml;
    exports com.najmdevstudio;
}
