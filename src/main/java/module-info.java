module python.subset.translator.coursework {
    requires javafx.base;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    opens ru.study.pytranslator.ui to javafx.fxml;
    exports ru.study.pytranslator.ui;
}