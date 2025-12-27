package com.example.timemanager.util;

public enum Status {
    TODO("К выполнению"),
    IN_PROGRESS("В работе"),
    DONE("Выполнено");

    private final String displayName;

    Status(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}