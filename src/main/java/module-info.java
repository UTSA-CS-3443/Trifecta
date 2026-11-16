module edu.utsa.cs3443.trifecta {
    requires javafx.controls;
    requires javafx.fxml;


    opens edu.utsa.cs3443.trifecta to javafx.fxml;
    exports edu.utsa.cs3443.trifecta;
}