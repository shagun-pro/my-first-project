@@ -0,0 +1,117 @@
import java.sql.*;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class ClearAgenda extends Application {

    private static final String TASKS_FILE = "tasks.txt";
    private final ObservableList<String> tasks = FXCollections.observableArrayList();
    private ListView<String> listView;
    private TextField inputField;

    @Override
    public void start(Stage primaryStage) {
        // UI setup (frontend ~25 lines)
        listView = new ListView<>(tasks);
        inputField = new TextField();
        inputField.setPromptText("Enter new task...");

        Button addButton = new Button("Add");
        Button removeButton = new Button("Delete");

        addButton.setOnAction(e -> addTask());
        removeButton.setOnAction(e -> removeSelected());

        HBox inputBox = new HBox(10, inputField, addButton, removeButton);
        inputBox.setStyle("-fx-padding: 10;");

        BorderPane root = new BorderPane();
        root.setCenter(listView);
        root.setBottom(inputBox);

        Scene scene = new Scene(root, 400, 300);
        primaryStage.setTitle("Clear Agenda");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Load existing tasks from file on startup
        loadTasks();
    }

    // Backend logic: add task + save to file
    private void addTask() {
        String text = inputField.getText().trim();
        if (!text.isEmpty()) {
            tasks.add(text);
            saveToDatabase(text);
            inputField.clear();
            saveTasks(); // persist to file
        }
    }

    // Backend logic: remove selected task + save to file
    private void removeSelected() {
        String selected = listView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            tasks.remove(selected);
            saveTasks();
        }
    }

    // Backend logic: load tasks from file into ArrayList
    private void loadTasks() {
        Path path = Paths.get(TASKS_FILE);
        List<String> lines = new ArrayList<>();
        try {
            if (Files.exists(path)) {
                lines = Files.readAllLines(path);
            }
        } catch (IOException e) {
            new Alert(Alert.AlertType.WARNING, "Could not read tasks file.").showAndWait();
        }
        tasks.setAll(lines);
    }

    // Backend logic: save tasks (ArrayList) to file
    private void saveTasks() {
        try {
            Files.write(Paths.get(TASKS_FILE), tasks);
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Could not save tasks.").showAndWait();
        }
    }

    private void saveToDatabase(String task) {
    System.out.println("DB METHOD CALLED: "+ task);    
    String url = "jdbc:mysql://localhost:3306/clearagenda";
    String user = "root";
    String password = "YOUR_PASSWORD_HERE";

    try (Connection con = DriverManager.getConnection(url, user, password);
         PreparedStatement ps = con.prepareStatement("INSERT INTO tasks (task_name) VALUES (?)")) {

        ps.setString(1, task);
        int rows = ps.executeUpdate();
        System.out.println("Rows inserted: "+ rows);

    } catch (Exception e) {
        System.out.println("DB Error: " + e.getMessage());
    }
}

    public static void main(String[] args) {
        launch(args);
    }
}
