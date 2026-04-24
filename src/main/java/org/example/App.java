package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class App extends Application {

    private VBox fieldsContainer;
    private TextArea logArea;
    private Stage checkBoxStage;

    private final List<TextField> fields = new ArrayList<>();
    private final List<Label> checkBoxLabels = new ArrayList<>();
    private final List<Boolean> checkBoxesValues = new ArrayList<>();

    private final double minWidth = 288;
    private final double minHeight = 384;
    private final double maxWidth = 4096;
    private final double maxHeight = 3072;

    private final double buttonSize = 80;

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        HBox buttons = getButtons(primaryStage);

        fieldsContainer = new VBox(8);
        for (int i = 1; i <= 6; i++) addField();
        fieldsContainer.setMinHeight(128);

        ScrollPane scrollPane = new ScrollPane(fieldsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPadding(new Insets(8));

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setMaxHeight(256);
        logArea.setPrefHeight(256);
        logArea.setMinHeight(128);

        VBox mainBox = new VBox(8);
        mainBox.getChildren().addAll(scrollPane, logArea);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        VBox.setMargin(logArea, new Insets(8, 0, 0, 0));
        BorderPane.setMargin(mainBox, new Insets(8, 0, 0, 0));

        root.setTop(buttons);
        root.setCenter(mainBox);

        primaryStage.setMinHeight(minHeight);
        primaryStage.setMaxHeight(maxHeight);
        primaryStage.setMinWidth(minWidth);
        primaryStage.setMaxWidth(maxWidth);
        primaryStage.setScene(new Scene(root, 400, 500));
        primaryStage.setTitle("Главное окно");
        primaryStage.show();
    }

    private HBox getButtons(Stage primaryStage) {
        Button scaleBtn = new Button("Масштаб");
        Button checkBoxBtn = new Button("Флажки");
        Button manageBtn = new Button("Поля");

        scaleBtn.setPrefWidth(buttonSize);
        checkBoxBtn.setPrefWidth(buttonSize);
        manageBtn.setPrefWidth(buttonSize);

        scaleBtn.setOnAction(e -> openScaleWindow(primaryStage));
        checkBoxBtn.setOnAction(e -> openCheckBoxWindow());
        manageBtn.setOnAction(e -> openManageWindow());

        return new HBox(10, scaleBtn, checkBoxBtn, manageBtn);
    }

    // =========================
    // СОЗДАНИЕ ПОЛЯ
    // =========================
    private int addField() {
        HBox box = new HBox(10);

        int number = 1;
        while (true) {
            final int current = number;

            boolean exists = fields.stream().anyMatch(x -> {
                Label label = (Label) x.getParent().getChildrenUnmodifiable()
                        .stream()
                        .filter(s -> s instanceof Label)
                        .findFirst()
                        .orElse(null);

                if (label == null) return false;

                return Integer.parseInt(label.getText()) == current;
            });

            if (!exists) break;

            number++;
        }

        Label label = new Label(String.valueOf(number));
        TextField field = new TextField(String.valueOf(number));
        HBox.setHgrow(field, Priority.ALWAYS);

        int index = fields.size();

        field.textProperty().addListener((obs, oldVal, newVal) -> {
            if (index < checkBoxLabels.size()) {
                checkBoxLabels.get(index).setText(newVal);
            }
            log("Изменено поле " + (index + 1) + ": " + newVal);
        });

        fields.add(field);

        box.getChildren().addAll(label, field);
        fieldsContainer.getChildren().add(box);

        return number;
    }

    // =========================
    // ОКНО МАСШТАБА
    // =========================
    private void openScaleWindow(Stage mainStage) {
        Stage stage = new Stage();

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        TextField input = new TextField();
        Button apply = getApplyButton(mainStage, input);

        HBox buttonBox = new HBox(apply);
        buttonBox.setAlignment(Pos.CENTER);

        root.getChildren().addAll(new VBox(6, new Label("Множитель:"), input), buttonBox);
        root.setAlignment(Pos.CENTER);

        stage.setResizable(false);
        stage.setScene(new Scene(root, 256, 128));
        stage.setTitle("Масштаб");
        stage.show();
    }

    private Button getApplyButton(Stage mainStage, TextField input) {
        Button apply = new Button("Применить");
        apply.setPrefWidth(buttonSize);

        apply.setOnAction(e -> {
            try {
                double scale = Double.parseDouble(input.getText());
                if (scale <= 0)
                {
                    log("Некорректное число: " + scale);
                    return;
                }
                mainStage.setWidth(Math.max(Math.min(mainStage.getWidth() * scale, maxWidth), minWidth));
                mainStage.setHeight(Math.max(Math.min(mainStage.getHeight() * scale, maxHeight), minHeight));
                log("Масштаб изменён: " + scale);
            } catch (Exception ex) {
                showError("Некорректное число");
            }
        });

        return apply;
    }

    // =========================
    // ОКНО ФЛАЖКОВ
    // =========================
    private void openCheckBoxWindow() {
        checkBoxStage = new Stage();

        reloadCheckboxesScene();

        checkBoxStage.setResizable(false);
        checkBoxStage.setTitle("Флажки");
        checkBoxStage.show();
    }

    private void reloadCheckboxesScene() {
        HBox root = new HBox();
        root.setAlignment(Pos.CENTER);

        HBox main = new HBox(8);
        main.setAlignment(Pos.CENTER);

        ScrollPane scrollPane = new ScrollPane(main);
        scrollPane.setFitToHeight(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setPadding(new Insets(8));
        root.getChildren().add(scrollPane);

        checkBoxLabels.clear();
        main.getChildren().clear();

        for (int i = 0; i < fields.size(); i++) {
            int index = i;

            VBox item = new VBox(4);
            item.setAlignment(Pos.CENTER);

            CheckBox cb = new CheckBox();
            Label label = new Label(fields.get(i).getText());

            item.getChildren().addAll(cb, label);

            if (checkBoxesValues.size() <= index) checkBoxesValues.add(false);
            cb.setSelected(checkBoxesValues.get(i));

            cb.selectedProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) fields.get(index).setFont(Font.font("System", javafx.scene.text.FontWeight.BOLD, 12));
                else fields.get(index).setFont(Font.getDefault());
                log("Флажок " + (index + 1) + ": " + newVal);
                checkBoxesValues.set(index, newVal);
            });

            checkBoxLabels.add(label);
            main.getChildren().add(item);
        }

        checkBoxStage.setScene(new Scene(root, 256, 128));
    }

    // =========================
    // ОКНО ПОЛЕЙ
    // =========================
    private void openManageWindow() {
        Stage stage = new Stage();

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        Button addBtn = new Button("Добавить");
        Button removeBtn = new Button("Удалить");

        TextField input = new TextField();
        input.setPromptText("Номер");

        addBtn.setPrefWidth(buttonSize);
        removeBtn.setPrefWidth(buttonSize);

        addBtn.setOnAction(e -> {
            log("Добавлено поле " + addField());
            reloadCheckboxesScene();
        });

        removeBtn.setOnAction(e -> {
            try {
                final int number = Integer.parseInt(input.getText());

                int index = -1;
                for (int i = 0; i < fields.size(); ++i)
                {
                    Label label = (Label) (fields.get(i).getParent().getChildrenUnmodifiable()
                            .stream()
                            .filter(s -> s instanceof Label)
                            .findFirst()
                            .orElse(null));

                    if (label != null && Integer.parseInt(label.getText()) == number)
                    {
                        index = i;
                        break;
                    }
                }

                if (index == -1) {
                    throw new Exception();
                }

                fields.remove(index);
                fieldsContainer.getChildren().remove(index);
                checkBoxesValues.remove(index);

                log("Удалено поле " + (number));
                reloadCheckboxesScene();

            } catch (Exception ex) {
                showError("Некорректный номер");
            }
        });

        VBox buttonBox = new VBox(8, addBtn, removeBtn);
        buttonBox.setAlignment(Pos.CENTER);

        root.getChildren().addAll(buttonBox, input);
        root.setAlignment(Pos.CENTER);

        stage.setResizable(false);
        stage.setScene(new Scene(root, 256, 128));
        stage.setTitle("Поля");
        stage.show();
    }

    private void log(String text) {
        logArea.appendText(text + "\n");
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch();
    }
}