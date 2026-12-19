package com.vclient.module;

public enum Category {
    VISUALS("Visuals"),
    HANDS("Hands"),
    INTERFACE("Interface");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
