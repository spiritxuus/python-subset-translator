package ru.study.pytranslator.ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import ru.study.pytranslator.lexer.Lexer;
import ru.study.pytranslator.lexer.Token;
import ru.study.pytranslator.translation.OperationRow;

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

    private final Lexer lexer = new Lexer();


    @FXML
    void handleAnalyze(ActionEvent event) {

    }

    @FXML
    void handleLoadFile(ActionEvent event) {

    }

}
