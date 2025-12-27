package com.example.timemanager.model;

import java.io.Serializable;

public class Tag implements Serializable {
    private final String name;

    public Tag(String name) {
        this.name = name.trim();
    }

    public String getName() { return name; }

    @Override
    public String toString() { return name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tag)) return false;
        Tag tag = (Tag) o;
        return name.equals(tag.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}