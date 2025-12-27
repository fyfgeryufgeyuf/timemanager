package com.example.timemanager.service;

import com.example.timemanager.model.Task;
import com.example.timemanager.model.Tag;
import com.example.timemanager.repository.DataRepository;
import com.example.timemanager.util.Priority;
import com.example.timemanager.util.Status;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.PieChart;

import java.util.List;
import java.util.stream.Collectors;

public class TaskService {
    private final DataRepository repository;

    public TaskService(DataRepository repository) {
        this.repository = repository;
    }

    public void addTask(Task task) {
        repository.getTasks().add(task);
    }

    public void removeTask(Task task) {
        repository.getTasks().remove(task);
    }

    /**
     * Исправленный метод поиска.
     * Теперь он безопасен (не падает от null) и ищет по всем полям.
     */
    public ObservableList<Task> searchTasks(String query) {
        if (query == null || query.trim().isEmpty()) {
            return repository.getTasks();
        }

        String lowerQuery = query.toLowerCase().trim();

        // Фильтруем список и возвращаем новый ObservableList
        List<Task> filteredList = repository.getTasks().stream()
                .filter(task -> matchesSearch(task, lowerQuery))
                .collect(Collectors.toList());

        return FXCollections.observableArrayList(filteredList);
    }

    private boolean matchesSearch(Task task, String query) {
        // Проверка названия
        if (task.getTitle() != null && task.getTitle().toLowerCase().contains(query)) {
            return true;
        }
        // Проверка описания
        if (task.getDescription() != null && task.getDescription().toLowerCase().contains(query)) {
            return true;
        }
        // Проверка проекта
        if (task.getProject() != null && task.getProject().getName().toLowerCase().contains(query)) {
            return true;
        }
        // Проверка категории
        if (task.getCategory() != null && task.getCategory().getName().toLowerCase().contains(query)) {
            return true;
        }
        // Проверка тегов
        for (Tag tag : task.getTags()) {
            if (tag.getName().toLowerCase().contains(query)) {
                return true;
            }
        }
        return false;
    }

    // --- Методы для аналитики ---

    public List<PieChart.Data> getProductivityPieData() {
        int totalEstimated = repository.getTasks().stream()
                .mapToInt(Task::getEstimatedMinutes)
                .sum();

        int totalSpentDone = repository.getTasks().stream()
                .filter(t -> t.getStatus() == Status.DONE)
                .mapToInt(Task::getSpentMinutes)
                .sum();

        // Чтобы график был красивым, добавим "Остаток" или сравним план/факт
        // Но для простоты коэффициента продуктивности:
        double efficiency = totalEstimated > 0 ? (double) totalSpentDone / totalEstimated * 100 : 0;

        // Для круговой диаграммы покажем "Полезное время" vs "Потери/Прочее"
        // (Это условная визуализация для курсовой)
        return List.of(
                new PieChart.Data("Эффективное время", totalSpentDone),
                new PieChart.Data("Оценка (остаток)", Math.max(0, totalEstimated - totalSpentDone))
        );
    }

    public double calculateProductivityCoefficient() {
        int totalEstimated = repository.getTasks().stream()
                .filter(t -> t.getStatus() == Status.DONE)
                .mapToInt(Task::getEstimatedMinutes)
                .sum();

        int totalSpent = repository.getTasks().stream()
                .filter(t -> t.getStatus() == Status.DONE)
                .mapToInt(Task::getSpentMinutes)
                .sum();

        if (totalSpent == 0) return 0.0;
        return (double) totalEstimated / totalSpent;
    }

    public List<PieChart.Data> getStatusDistributionData() {
        long todoCount = repository.getTasks().stream().filter(t -> t.getStatus() == Status.TODO).count();
        long inProgressCount = repository.getTasks().stream().filter(t -> t.getStatus() == Status.IN_PROGRESS).count();
        long doneCount = repository.getTasks().stream().filter(t -> t.getStatus() == Status.DONE).count();

        return List.of(
                new PieChart.Data("К выполнению (" + todoCount + ")", todoCount),
                new PieChart.Data("В работе (" + inProgressCount + ")", inProgressCount),
                new PieChart.Data("Выполнено (" + doneCount + ")", doneCount)
        );
    }

    public List<PieChart.Data> getPriorityDistributionData() {
        long lowCount = repository.getTasks().stream().filter(t -> t.getPriority() == Priority.LOW).count();
        long mediumCount = repository.getTasks().stream().filter(t -> t.getPriority() == Priority.MEDIUM).count();
        long highCount = repository.getTasks().stream().filter(t -> t.getPriority() == Priority.HIGH).count();

        return List.of(
                new PieChart.Data("Низкий (" + lowCount + ")", lowCount),
                new PieChart.Data("Средний (" + mediumCount + ")", mediumCount),
                new PieChart.Data("Высокий (" + highCount + ")", highCount)
        );
    }

    public String getAnalyticsSummary() {
        int totalTasks = repository.getTasks().size();
        long doneTasks = repository.getTasks().stream().filter(t -> t.getStatus() == Status.DONE).count();
        double coef = calculateProductivityCoefficient();

        return String.format(
                "Всего задач: %d\n" +
                        "Завершено: %d\n" +
                        "Коэфф. продуктивности: %.2f\n" +
                        "(Кп = Оценка / Факт по завершенным)",
                totalTasks, doneTasks, coef
        );
    }
}