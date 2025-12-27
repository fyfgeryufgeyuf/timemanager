package com.example.timemanager.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Project implements Serializable {
    private String name;
    private LocalDate deadline;

    public Project(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    @Override
    public String toString() { return getName(); }
}