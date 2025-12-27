package com.example.timemanager.repository;

import com.example.timemanager.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DataRepository {
    private static final String FILE_NAME = "data.ser";

    private final ObservableList<Task> tasks = FXCollections.observableArrayList();
    private final ObservableList<Project> projects = FXCollections.observableArrayList();
    private final ObservableList<Category> categories = FXCollections.observableArrayList();
    private final ObservableList<Tag> tags = FXCollections.observableArrayList();

    public ObservableList<Task> getTasks() { return tasks; }
    public ObservableList<Project> getProjects() { return projects; }
    public ObservableList<Category> getCategories() { return categories; }
    public ObservableList<Tag> getTags() { return tags; }

    @SuppressWarnings("unchecked")
    public void load() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            System.out.println("Файл данных не существует, используется новый репозиторий");
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            // Загружаем данные в обратном порядке сохранения
            ArrayList<Tag> loadedTags = (ArrayList<Tag>) ois.readObject();
            ArrayList<Category> loadedCategories = (ArrayList<Category>) ois.readObject();
            ArrayList<Project> loadedProjects = (ArrayList<Project>) ois.readObject();
            ArrayList<Task> loadedTasks = (ArrayList<Task>) ois.readObject();

            // Очищаем текущие коллекции
            tags.clear();
            categories.clear();
            projects.clear();
            tasks.clear();

            // Восстанавливаем данные
            tags.addAll(loadedTags);
            categories.addAll(loadedCategories);
            projects.addAll(loadedProjects);
            tasks.addAll(loadedTasks);

            // Восстанавливаем связи между объектами
            for (Task task : tasks) {
                // Инициализируем свойства JavaFX
                task.initProperties();

                // Восстанавливаем ссылки на объекты
                if (task.getProject() != null) {
                    String projectName = task.getProject().getName();
                    task.setProject(projects.stream()
                            .filter(p -> p.getName().equals(projectName))
                            .findFirst()
                            .orElse(null));
                }

                if (task.getCategory() != null) {
                    String categoryName = task.getCategory().getName();
                    task.setCategory(categories.stream()
                            .filter(c -> c.getName().equals(categoryName))
                            .findFirst()
                            .orElse(null));
                }

                // Восстанавливаем теги
                List<Tag> taskTags = new ArrayList<>();
                for (Tag tag : task.getTags()) {
                    String tagName = tag.getName();
                    Tag existingTag = tags.stream()
                            .filter(t -> t.getName().equals(tagName))
                            .findFirst()
                            .orElse(null);
                    if (existingTag != null) {
                        taskTags.add(existingTag);
                    }
                }
                task.setTags(taskTags);
            }

            System.out.println("Данные успешно загружены: " +
                    tasks.size() + " задач, " +
                    projects.size() + " проектов");

        } catch (EOFException e) {
            System.out.println("Файл данных пуст или поврежден");
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "Ошибка загрузки данных: " + e.getMessage());
            alert.showAndWait();
        }
    }

    public void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            // Сохраняем в обратном порядке для удобной загрузки связей
            oos.writeObject(new ArrayList<>(tags));
            oos.writeObject(new ArrayList<>(categories));
            oos.writeObject(new ArrayList<>(projects));
            oos.writeObject(new ArrayList<>(tasks));

            System.out.println("Данные успешно сохранены");

        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "Ошибка сохранения данных: " + e.getMessage());
            alert.showAndWait();
        }
    }
}