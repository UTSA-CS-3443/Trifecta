module edu.utsa.cs3443.trifecta {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;


    opens edu.utsa.cs3443.trifecta to javafx.fxml;
    exports edu.utsa.cs3443.trifecta;
    exports edu.utsa.cs3443.trifecta.modules;
    opens edu.utsa.cs3443.trifecta.modules to javafx.fxml;
}