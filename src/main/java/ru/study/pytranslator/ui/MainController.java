package ru.study.pytranslator.ui;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import ru.study.pytranslator.lexer.Lexer;
import ru.study.pytranslator.lexer.LexerException;
import ru.study.pytranslator.lexer.Token;
import ru.study.pytranslator.parser.ParseException;
import ru.study.pytranslator.parser.ascending.AscendingParser;
import ru.study.pytranslator.translation.OperationRow;
import ru.study.pytranslator.translation.TranslationResult;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MainController {
    //Поле исходного кода
    @FXML
    private TextArea codeTextArea;

    //Таблица токенов
    @FXML
    private TableView<Token> tokenTable;

    @FXML
    private TableColumn<Token, String> tokenTypeColumn;

    @FXML
    private TableColumn<Token, String> tokenValueColumn;

    @FXML
    private TableColumn<Token, Integer> tokenLineColumn;

    @FXML
    private TableColumn<Token, Integer> tokenColumnColumn;

    //Матрица операций
    @FXML
    private TableView<OperationRow> operationTable;

    @FXML
    private TableColumn<OperationRow, String> operatorColumn;

    @FXML
    private TableColumn<OperationRow, String> firstOperandColumn;

    @FXML
    private TableColumn<OperationRow, String> secondOperandColumn;

    @FXML
    private TableColumn<OperationRow, String> resultColumn;

    //Поля результатов
    @FXML
    private TextArea errorTextArea;

    @FXML
    private TextArea generatedCodeTextArea;

    @FXML
    private ComboBox<String> themeComboBox;

    @FXML
    private ComboBox<String> fontSizeComboBox;

    private final Lexer lexer = new Lexer();

    @FXML
    private void initialize() {
        tokenTypeColumn.setCellValueFactory(
                cell ->
                        new ReadOnlyStringWrapper(cell.getValue().getType().toString()));
        tokenValueColumn.setCellValueFactory(
                cell ->
                        new ReadOnlyStringWrapper(cell.getValue().getValue()));
        tokenLineColumn.setCellValueFactory(
                cell ->
                        new ReadOnlyObjectWrapper<>(cell.getValue().getLine()));
        tokenColumnColumn.setCellValueFactory(
                cell ->
                        new ReadOnlyObjectWrapper<>(cell.getValue().getColumn()));

        operatorColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getOperator()));
        firstOperandColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getFirstOperand()));
        secondOperandColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getSecondOperand() == null
                                ? "" : cell.getValue().getSecondOperand()));
        resultColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getResult()));

        codeTextArea.setPromptText("Введите исходный код или загрузите его из файла...");
        generatedCodeTextArea.setPromptText("Здесь появится сгенерированный Jasmin-код.");
        errorTextArea.setPromptText("Здесь будут отображаться ошибки и результат анализа.");

        themeComboBox.getItems().addAll("Source like",
                "HL1",
                "Стандартная (Modena)");
        themeComboBox.setValue("Source like");

        fontSizeComboBox.getItems().addAll("Стандарт",
                "125%",
                "150%",
                "175%",
                "200%");
        fontSizeComboBox.setValue("Стандарт");
    }

    @FXML
    private void handleAnalyze(ActionEvent event) {
        clearResults();

        String source = codeTextArea.getText();
        if (source == null || source.isBlank()) {
            showError("Исходный код отсутствует. Введите программу или загрузите файл.");
            return;
        }

        List<Token> tokens;
        try {
            tokens = lexer.tokenize(source);
            tokenTable.getItems().setAll(tokens);
        } catch (LexerException exception) {
            showError(exception.getMessage());
            return;
        }

        AscendingParser parser = new AscendingParser(tokens);
        try {
            parser.parse();

            updateOperationTable(parser.getTranslationResults());

            String generatedCode = parser.getGeneratedCode();
            generatedCodeTextArea.setText(generatedCode);

            Path outputFile = parser.writeGeneratedCode(Path.of("target", "generated-jasmin"));

            errorTextArea.setText("Ошибок не обнаружено.\n\n" +
                            "Анализ программы успешно завершён.\n" +
                            "Jasmin-код сохранён:\n" +
                            outputFile.toAbsolutePath());
        } catch (ParseException exception) {
            updateOperationTable(parser.getTranslationResults());
            showError(exception.getMessage());
        } catch (IOException exception) {
            showError("Ошибка сохранения Jasmin-кода:\n" + exception.getMessage());
        } catch (RuntimeException exception) {
            exception.printStackTrace();
            showError("Внутренняя ошибка приложения:\n" + exception.getMessage());
        }
    }

    @FXML
    void handleLoadFile(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите файл с исходным кодом");

        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Исходные файлы", "*.py"),
                new FileChooser.ExtensionFilter("Все файлы", "*.*"));

        Path examplesPath = Paths.get(System.getProperty("user.dir"), "src", "main", "resources", "examples");
        File initialDir = examplesPath.toFile();
        if (initialDir.exists() && initialDir.isDirectory()) {
            fileChooser.setInitialDirectory(initialDir);
        }

        File selectedFile = fileChooser.showOpenDialog(codeTextArea.getScene().getWindow());
        if (selectedFile == null) {
            return;
        }

        try {
            String source = Files.readString(selectedFile.toPath(), StandardCharsets.UTF_8);
            codeTextArea.setText(source);
            clearResults();
        } catch (IOException exception) {
            showError("Ошибка загрузки файла:\n" + exception.getMessage());
        }
    }

    @FXML
    void handleThemeChange() {
        Scene scene = codeTextArea.getScene();
        if (scene == null) {
            return;
        }

        scene.getStylesheets().clear();

        String selected = themeComboBox.getValue();
        String cssPath = switch (selected) {
            case "HL1" -> "/ru/study/pytranslator/styles.css";
            case "Source like" -> "/ru/study/pytranslator/styles2.css";
            default -> null;
        };

        if (cssPath != null) {
            String cssUrl = Objects.requireNonNull(getClass().getResource(cssPath)).toExternalForm();
            scene.getStylesheets().add(cssUrl);
        }
    }

    @FXML
    void handleFontSizeChange() {
        Scene scene = codeTextArea.getScene();
        if (scene == null) {
            return;
        }

        String selected = fontSizeComboBox.getValue();
        if (selected == null) {
            return;
        }

        String fontSizeStyle = switch (selected) {
            case "125%" -> "-fx-font-size: 15px;";
            case "150%" -> "-fx-font-size: 18px;";
            case "175%" -> "-fx-font-size: 21px;";
            case "200%" -> "-fx-font-size: 24px;";
            default -> "";
        };

        scene.getRoot().setStyle(fontSizeStyle);
        codeTextArea.setStyle(fontSizeStyle);
        generatedCodeTextArea.setStyle(fontSizeStyle);
        errorTextArea.setStyle(fontSizeStyle);
        tokenTable.setStyle(fontSizeStyle);
        operationTable.setStyle(fontSizeStyle);
    }

    private void updateOperationTable(List<TranslationResult> results) {
        List<OperationRow> rows = new ArrayList<>();

        for (TranslationResult result : results) {
            rows.addAll(result.getOperationMatrix());
        }

        operationTable.getItems().setAll(rows);
    }

    private void clearResults() {
        tokenTable.getItems().clear();
        operationTable.getItems().clear();
        generatedCodeTextArea.clear();
        errorTextArea.clear();
    }

    private void showError(String message) {
        errorTextArea.setText(message);
    }

}
