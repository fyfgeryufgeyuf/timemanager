package com.example.timemanager.ui;

import com.example.timemanager.model.*;
import com.example.timemanager.repository.DataRepository;
import com.example.timemanager.service.TaskService;
import com.example.timemanager.util.Priority;
import com.example.timemanager.util.Status;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.stream.Collectors;

public class MainApp extends Application {

    private final DataRepository repository = new DataRepository();
    private final TaskService taskService = new TaskService(repository);

    private TableView<Task> taskTable;
    private ComboBox<Project> projectCombo;
    private ComboBox<Category> categoryCombo;
    private ComboBox<Priority> priorityCombo;
    private ComboBox<Status> statusCombo;
    private TextField searchField;

    // Элементы аналитики
    private PieChart productivityChart;
    private PieChart statusChart;
    private PieChart priorityChart;
    private TextArea analyticsSummary;

    @Override
    public void start(Stage primaryStage) {
        // Загрузка данных из data.ser
        repository.load();

        BorderPane root = new BorderPane();
        root.setTop(createMenuBar());

        // 1. Инициализация панели аналитики
        HBox analyticsPane = createAnalyticsPane();
        root.setBottom(analyticsPane);

        // 2. Инициализация центрального лейаута
        root.setCenter(createMainLayout());

        Scene scene = new Scene(root, 1100, 750);
        primaryStage.setTitle("Тайм-менеджер: Планировщик задач");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Автосохранение при закрытии окна
        primaryStage.setOnCloseRequest(e -> repository.save());
    }

    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();

        Menu fileMenu = new Menu("Файл");
        MenuItem saveItem = new MenuItem("Сохранить сейчас");
        saveItem.setOnAction(e -> repository.save());
        MenuItem exitItem = new MenuItem("Выход");
        exitItem.setOnAction(e -> {
            repository.save();
            System.exit(0);
        });
        fileMenu.getItems().addAll(saveItem, new SeparatorMenuItem(), exitItem);

        Menu manageMenu = new Menu("Управление");
        MenuItem addProjectItem = new MenuItem("Добавить проект...");
        addProjectItem.setOnAction(e -> addNewProject());
        MenuItem addCategoryItem = new MenuItem("Добавить категорию...");
        addCategoryItem.setOnAction(e -> addNewCategory());
        manageMenu.getItems().addAll(addProjectItem, addCategoryItem);

        Menu helpMenu = new Menu("Справка");
        MenuItem aboutItem = new MenuItem("О программе");
        aboutItem.setOnAction(e -> showAbout());
        helpMenu.getItems().add(aboutItem);

        menuBar.getMenus().addAll(fileMenu, manageMenu, helpMenu);
        return menuBar;
    }

    private VBox createMainLayout() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        // Поиск
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchField = new TextField();
        searchField.setPromptText("Поиск по названию, тегам, описанию...");
        searchField.setPrefWidth(400);

        Button searchBtn = new Button("Найти");
        searchBtn.setOnAction(e -> performSearch());

        Button resetBtn = new Button("Сброс");
        resetBtn.setOnAction(e -> {
            searchField.clear();
            updateTaskTable(repository.getTasks());
        });

        searchBox.getChildren().addAll(new Label("Поиск:"), searchField, searchBtn, resetBtn);

        // Таблица
        taskTable = createTaskTable();
        updateTaskTable(repository.getTasks());

        VBox.setVgrow(taskTable, javafx.scene.layout.Priority.ALWAYS);

        // Форма
        TitledPane formPane = new TitledPane("Параметры задачи", createTaskForm());
        formPane.setExpanded(true);

        vbox.getChildren().addAll(searchBox, taskTable, formPane);
        return vbox;
    }

    private TableView<Task> createTaskTable() {
        TableView<Task> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Столбец кнопок
        TableColumn<Task, Void> actionsCol = new TableColumn<>("Действия");
        actionsCol.setPrefWidth(100);
        actionsCol.setMaxWidth(100);
        actionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("✎");
            private final Button deleteBtn = new Button("✖");
            private final HBox buttons = new HBox(5, editBtn, deleteBtn);
            {
                editBtn.setTooltip(new Tooltip("Редактировать"));
                editBtn.setOnAction(e -> selectTaskForEditing(getTableView().getItems().get(getIndex())));
                deleteBtn.setTooltip(new Tooltip("Удалить"));
                deleteBtn.setStyle("-fx-text-fill: red;");
                deleteBtn.setOnAction(e -> deleteTask(getTableView().getItems().get(getIndex())));
                buttons.setAlignment(Pos.CENTER);
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : buttons);
            }
        });

        TableColumn<Task, String> titleCol = new TableColumn<>("Название");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Task, String> statusCol = new TableColumn<>("Статус");
        statusCol.setCellValueFactory(cell -> cell.getValue().statusProperty().asString());

        TableColumn<Task, String> priorityCol = new TableColumn<>("Приоритет");
        priorityCol.setCellValueFactory(cell -> cell.getValue().priorityProperty().asString());

        TableColumn<Task, LocalDate> dueCol = new TableColumn<>("Срок");
        dueCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));

        TableColumn<Task, String> projectCol = new TableColumn<>("Проект");
        projectCol.setCellValueFactory(cell -> {
            Project p = cell.getValue().getProject();
            return new javafx.beans.property.SimpleStringProperty(p != null ? p.getName() : "-");
        });

        TableColumn<Task, String> tagsCol = new TableColumn<>("Теги");
        tagsCol.setCellValueFactory(cell -> {
            String s = cell.getValue().getTags().stream().map(Tag::getName).collect(Collectors.joining(", "));
            return new javafx.beans.property.SimpleStringProperty(s);
        });

        table.getColumns().addAll(actionsCol, titleCol, statusCol, priorityCol, dueCol, projectCol, tagsCol);
        return table;
    }

    private HBox createAnalyticsPane() {
        HBox mainBox = new HBox(20);
        mainBox.setPadding(new Insets(15));
        mainBox.setAlignment(Pos.CENTER);
        mainBox.setStyle("-fx-background-color: #f4f4f4; -fx-border-color: #ddd; -fx-border-width: 1 0 0 0;");

        VBox summaryBox = new VBox(5);
        Label lblSummary = new Label("Сводка системы:");
        lblSummary.setStyle("-fx-font-weight: bold;");
        analyticsSummary = new TextArea();
        analyticsSummary.setEditable(false);
        analyticsSummary.setPrefSize(200, 150);
        analyticsSummary.setWrapText(true);
        summaryBox.getChildren().addAll(lblSummary, analyticsSummary);

        productivityChart = createPieChartWithLegend("Эффективность");
        statusChart = createPieChartWithLegend("Статусы задач");
        priorityChart = createPieChartWithLegend("Приоритетность");

        mainBox.getChildren().addAll(summaryBox, productivityChart, statusChart, priorityChart);
        return mainBox;
    }

    private PieChart createPieChartWithLegend(String title) {
        PieChart chart = new PieChart();
        chart.setTitle(title);
        chart.setLabelsVisible(false);
        chart.setLegendVisible(true);
        chart.setLegendSide(Side.BOTTOM); // Установка легенды вниз
        chart.setPrefSize(300, 250);
        return chart;
    }

    private void updateAnalytics() {
        if (analyticsSummary == null) return;
        analyticsSummary.setText(taskService.getAnalyticsSummary());
        productivityChart.setData(FXCollections.observableArrayList(taskService.getProductivityPieData()));
        statusChart.setData(FXCollections.observableArrayList(taskService.getStatusDistributionData()));
        priorityChart.setData(FXCollections.observableArrayList(taskService.getPriorityDistributionData()));
    }

    private GridPane createTaskForm() {
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(10));

        TextField titleField = new TextField();
        TextArea descArea = new TextArea(); descArea.setPrefRowCount(2);

        priorityCombo = new ComboBox<>(FXCollections.observableArrayList(Priority.values()));
        statusCombo = new ComboBox<>(FXCollections.observableArrayList(Status.values()));
        DatePicker duePicker = new DatePicker(LocalDate.now());

        TextField estField = new TextField("60");
        TextField spentField = new TextField("0");

        projectCombo = new ComboBox<>(repository.getProjects());
        categoryCombo = new ComboBox<>(repository.getCategories());
        TextField tagsField = new TextField();
        tagsField.setPromptText("Тег1, Тег2...");

        Button addBtn = new Button("Создать новую");
        addBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
        addBtn.setOnAction(e -> {
            if(titleField.getText().isEmpty()) { showAlert("Название обязательно!"); return; }
            Task t = new Task(titleField.getText());
            fillTaskData(t, descArea, duePicker, estField, spentField, tagsField);
            taskService.addTask(t);
            updateTaskTable(repository.getTasks());
        });

        Button saveBtn = new Button("Обновить выбранную");
        saveBtn.setOnAction(e -> {
            Task selected = taskTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Ничего не выбрано!");
                return;
            }
            selected.setTitle(titleField.getText());
            fillTaskData(selected, descArea, duePicker, estField, spentField, tagsField);
            taskTable.refresh();
            updateAnalytics();
        });

        // Слушатель для заполнения формы при клике на таблицу
        taskTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                titleField.setText(newVal.getTitle());
                descArea.setText(newVal.getDescription());
                priorityCombo.setValue(newVal.getPriority());
                statusCombo.setValue(newVal.getStatus());
                duePicker.setValue(newVal.getDueDate());
                estField.setText(String.valueOf(newVal.getEstimatedMinutes()));
                spentField.setText(String.valueOf(newVal.getSpentMinutes()));
                projectCombo.setValue(newVal.getProject());
                categoryCombo.setValue(newVal.getCategory());
                tagsField.setText(newVal.getTags().stream().map(Tag::getName).collect(Collectors.joining(", ")));
            }
        });

        grid.addRow(0, new Label("Название:"), titleField, new Label("Приоритет:"), priorityCombo);
        grid.addRow(1, new Label("Описание:"), descArea, new Label("Статус:"), statusCombo);
        grid.addRow(2, new Label("Срок:"), duePicker, new Label("Время (план/факт):"), new HBox(5, estField, new Label("/"), spentField));
        grid.addRow(3, new Label("Проект:"), projectCombo, new Label("Категория:"), categoryCombo);
        grid.addRow(4, new Label("Теги:"), tagsField);
        grid.add(new HBox(10, addBtn, saveBtn), 1, 5, 2, 1);

        return grid;
    }

    private void fillTaskData(Task t, TextArea d, DatePicker dp, TextField e, TextField s, TextField tags) {
        t.setDescription(d.getText());
        t.setPriority(priorityCombo.getValue());
        t.setStatus(statusCombo.getValue());
        t.setDueDate(dp.getValue());
        t.setProject(projectCombo.getValue());
        t.setCategory(categoryCombo.getValue());
        try {
            t.setEstimatedMinutes(Integer.parseInt(e.getText()));
            t.setSpentMinutes(Integer.parseInt(s.getText()));
        } catch (Exception ex) {}
        t.getTags().clear();
        if(!tags.getText().isEmpty()) {
            for(String tag : tags.getText().split(",")) t.getTags().add(new Tag(tag.trim()));
        }
    }

    private void addNewProject() {
        TextInputDialog d = new TextInputDialog();
        d.setTitle("Проекты");
        d.setHeaderText("Новый проект");
        d.showAndWait().ifPresent(n -> repository.getProjects().add(new Project(n)));
    }

    private void addNewCategory() {
        TextInputDialog d = new TextInputDialog();
        d.setTitle("Категории");
        d.setHeaderText("Новая категория");
        d.showAndWait().ifPresent(n -> repository.getCategories().add(new Category(n)));
    }

    private void performSearch() {
        updateTaskTable(taskService.searchTasks(searchField.getText()));
    }

    private void updateTaskTable(ObservableList<Task> tasks) {
        taskTable.setItems(tasks);
        taskTable.refresh();
        updateAnalytics();
    }

    private void selectTaskForEditing(Task task) {
        taskTable.getSelectionModel().select(task);
    }

    private void deleteTask(Task task) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText(null);
        alert.setContentText("Удалить задачу \"" + task.getTitle() + "\"?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                taskService.removeTask(task);
                updateTaskTable(repository.getTasks());
            }
        });
    }

    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("О программе");
        alert.setHeaderText("Тайм-Менеджер v2.0");
        alert.setContentText("Курсовая работа.\nСтудент: Жуков А.Е.\n\nДанные хранятся в корневом файле data.ser.");
        alert.showAndWait();
    }

    private void showAlert(String msg) {
        new Alert(Alert.AlertType.WARNING, msg).showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}