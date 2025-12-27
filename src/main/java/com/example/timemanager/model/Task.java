package com.example.timemanager.model;

import com.example.timemanager.util.Priority;
import com.example.timemanager.util.Status;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Task implements Serializable {
    private String title;
    private String description;
    private Priority priority = Priority.MEDIUM;
    private Status status = Status.TODO;
    private LocalDate dueDate;
    private int estimatedMinutes = 60;
    private int spentMinutes = 0;
    private Project project;
    private Category category;
    private List<Tag> tags = new ArrayList<>();

    // Для JavaFX свойств (не сериализуются)
    private transient StringProperty titleProperty;
    private transient StringProperty descriptionProperty;
    private transient ObjectProperty<Priority> priorityProperty;
    private transient ObjectProperty<Status> statusProperty;
    private transient ObjectProperty<LocalDate> dueDateProperty;
    private transient IntegerProperty estimatedMinutesProperty;
    private transient IntegerProperty spentMinutesProperty;
    private transient ObjectProperty<Project> projectProperty;
    private transient ObjectProperty<Category> categoryProperty;
    private transient ListProperty<Tag> tagsProperty;

    public Task(String title) {
        this.title = title;
        initProperties();
    }

    // ИЗМЕНЕНО: public вместо private
    public void initProperties() {
        titleProperty = new SimpleStringProperty(title);
        descriptionProperty = new SimpleStringProperty(description);
        priorityProperty = new SimpleObjectProperty<>(priority);
        statusProperty = new SimpleObjectProperty<>(status);
        dueDateProperty = new SimpleObjectProperty<>(dueDate);
        estimatedMinutesProperty = new SimpleIntegerProperty(estimatedMinutes);
        spentMinutesProperty = new SimpleIntegerProperty(spentMinutes);
        projectProperty = new SimpleObjectProperty<>(project);
        categoryProperty = new SimpleObjectProperty<>(category);
        tagsProperty = new SimpleListProperty<>(FXCollections.observableArrayList(tags));
    }

    // Геттеры/сеттеры для полей
    public String getTitle() { return title; }
    public void setTitle(String title) {
        this.title = title;
        if (titleProperty != null) titleProperty.set(title);
    }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
        if (descriptionProperty != null) descriptionProperty.set(description);
    }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) {
        this.priority = priority;
        if (priorityProperty != null) priorityProperty.set(priority);
    }

    public Status getStatus() { return status; }
    public void setStatus(Status status) {
        this.status = status;
        if (statusProperty != null) statusProperty.set(status);
    }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
        if (dueDateProperty != null) dueDateProperty.set(dueDate);
    }

    public int getEstimatedMinutes() { return estimatedMinutes; }
    public void setEstimatedMinutes(int minutes) {
        this.estimatedMinutes = minutes;
        if (estimatedMinutesProperty != null) estimatedMinutesProperty.set(minutes);
    }

    public int getSpentMinutes() { return spentMinutes; }
    public void setSpentMinutes(int minutes) {
        this.spentMinutes = minutes;
        if (spentMinutesProperty != null) spentMinutesProperty.set(minutes);
    }

    public Project getProject() { return project; }
    public void setProject(Project project) {
        this.project = project;
        if (projectProperty != null) projectProperty.set(project);
    }

    public Category getCategory() { return category; }
    public void setCategory(Category category) {
        this.category = category;
        if (categoryProperty != null) categoryProperty.set(category);
    }

    public List<Tag> getTags() { return tags; }
    public void setTags(List<Tag> tags) {
        this.tags = tags;
        if (tagsProperty != null) tagsProperty.setAll(tags);
    }

    // JavaFX свойства
    public StringProperty titleProperty() {
        if (titleProperty == null) initProperties();
        return titleProperty;
    }

    public StringProperty descriptionProperty() {
        if (descriptionProperty == null) initProperties();
        return descriptionProperty;
    }

    public ObjectProperty<Priority> priorityProperty() {
        if (priorityProperty == null) initProperties();
        return priorityProperty;
    }

    public ObjectProperty<Status> statusProperty() {
        if (statusProperty == null) initProperties();
        return statusProperty;
    }

    public ObjectProperty<LocalDate> dueDateProperty() {
        if (dueDateProperty == null) initProperties();
        return dueDateProperty;
    }

    public IntegerProperty estimatedMinutesProperty() {
        if (estimatedMinutesProperty == null) initProperties();
        return estimatedMinutesProperty;
    }

    public IntegerProperty spentMinutesProperty() {
        if (spentMinutesProperty == null) initProperties();
        return spentMinutesProperty;
    }

    public ObjectProperty<Project> projectProperty() {
        if (projectProperty == null) initProperties();
        return projectProperty;
    }

    public ObjectProperty<Category> categoryProperty() {
        if (categoryProperty == null) initProperties();
        return categoryProperty;
    }

    public ListProperty<Tag> tagsProperty() {
        if (tagsProperty == null) initProperties();
        return tagsProperty;
    }

    @Override
    public String toString() { return getTitle(); }
}